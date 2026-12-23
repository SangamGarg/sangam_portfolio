/*
 * Copyright (c) 2021 Alexander Shevelev
 *
 * Licensed under the MIT License;
 * ---------------------------------------
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.shevelev.page_turning_lib.page_curling.textures_manager

import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.util.Size
import com.shevelev.page_turning_lib.page_curling.*
import com.shevelev.page_turning_lib.page_curling.textures_manager.repository.BitmapLoader
import com.shevelev.page_turning_lib.page_curling.textures_manager.repository.BitmapProvider
import java.util.concurrent.Executors
import java.util.concurrent.Future

/**
 * Prepare exactly the textures CurlView may display or uncover during the next turn.
 * Publishing a complete set avoids sharing a single pending page between async loads.
 * The worker never mutates the GL meshes or calls into Compose.
 */
class PageTexturesManager(
    provider: BitmapProvider,
    private val viewInvalidator: CurlViewInvalidator
) {
    val pageCount = provider.total
    private val loader = BitmapLoader(provider)
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var task: Future<*>? = null
    private var generation = 0
    private var closed = false
    private var cachedSize: Size? = null
    private var textures: Map<Int, Bitmap> = emptyMap()
    private var loadingEventsHandler: PageLoadingEventsHandler? = null

    fun setOnLoadingListener(handler: PageLoadingEventsHandler?) {
        loadingEventsHandler = handler
    }

    // Called from the UI thread. A newer resize, page or disposal supersedes an older decode.
    fun init(pageTextureSize: Size, index: Int, reset: Boolean, updateTwoPagesNeeded: Boolean, completed: () -> Unit) {
        if (closed) return
        val request = ++generation
        task?.cancel(true)
        val previous = if (!reset && pageTextureSize == cachedSize) textures else emptyMap()
        val first = if (updateTwoPagesNeeded) (index - 2).coerceAtLeast(0) else index
        val indices = first..(index + 1).coerceAtMost(pageCount - 1)
        if (indices.all { it in previous }) {
            completed()
            loadingEventsHandler?.onLoadingCompleted()
            return
        }

        if (index !in previous) loadingEventsHandler?.onLoadingStarted()
        task = worker.submit {
            val prepared = LinkedHashMap<Int, Bitmap>()
            try {
                for (i in indices) {
                    if (Thread.currentThread().isInterrupted) return@submit
                    prepared[i] = previous[i] ?: loader.loadBitmap(i, pageTextureSize).let { source ->
                        try {
                            createTexture(pageTextureSize, source)
                        } finally {
                            source.recycle()
                        }
                    }
                }
            } catch (error: Exception) {
                reportFailure(request)
                return@submit
            } catch (error: OutOfMemoryError) {
                reportFailure(request)
                return@submit
            }
            main.post {
                if (closed || generation != request) return@post
                // Previously published textures may still be used by a mesh on the GL thread.
                textures = prepared
                cachedSize = pageTextureSize
                completed()
                loadingEventsHandler?.onLoadingCompleted()
            }
        }
    }

    private fun reportFailure(request: Int) {
        main.post {
            if (!closed && generation == request) {
                loadingEventsHandler?.onLoadingError()
                loadingEventsHandler?.onLoadingCompleted()
            }
        }
    }

    fun updatePage(page: CurlPage, size: Size, index: Int) {
        if (closed || cachedSize != size) return
        val texture = textures[index] ?: return
        val bitmap = texture.toSmart(false)
        page.setTexture(bitmap, PageSide.Front)
        page.setTexture(bitmap, PageSide.Back)
        page.setColor(Color.argb(50, 255, 255, 255), PageSide.Back)
        viewInvalidator.renderNow()
    }

    fun closeManager() {
        closed = true
        generation++
        loadingEventsHandler = null
        task?.cancel(true)
        worker.shutdownNow()
        main.removeCallbacksAndMessages(null)
        textures = emptyMap()
    }

    private fun createTexture(size: Size, sourceBitmap: Bitmap): Bitmap {
        val b = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.RGB_565) // For memory saving
        b.eraseColor(-0x1)
        val c = Canvas(b)
        val margin = 7

        // Thin frame around image
        val border = 3

        // Image's frame
        val r = Rect(margin, margin, size.width - margin, size.height - margin)

        // Scale image with saving proportions
        var imageWidth = r.width() - border * 2
        var imageHeight = imageWidth * sourceBitmap.height / sourceBitmap.width

        // Inscribe image in draw
        if (imageHeight > r.height() - border * 2) {
            imageHeight = r.height() - border * 2
            imageWidth = imageHeight * sourceBitmap.width / sourceBitmap.height
        }

        // Place image's rect on center
        r.left += (r.width() - imageWidth) / 2 - border
        r.right = r.left + imageWidth + border + border
        r.top += (r.height() - imageHeight) / 2 - border
        r.bottom = r.top + imageHeight + border + border

        val p = Paint()
        // Draw violet frame around image
        p.color = -0x3f3f40
        c.drawRect(r, p)
        r.left += border
        r.right -= border
        r.top += border
        r.bottom -= border

        c.drawBitmap(sourceBitmap, Rect(0, 0, sourceBitmap.width, sourceBitmap.height), r, p)
        return b
    }
}
