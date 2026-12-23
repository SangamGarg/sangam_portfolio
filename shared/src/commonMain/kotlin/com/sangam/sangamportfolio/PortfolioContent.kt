package com.sangam.sangamportfolio

import com.sangam.sangamportfolio.assets.*
import org.jetbrains.compose.resources.DrawableResource

internal const val CONTACT_EMAIL = "sangamgarg17@gmail.com"
internal const val CONTACT_NUMBER = "7210581614"
internal const val WEBSITE = "https://sangamgarg.in"
internal const val COFFEE = "https://buymeacoffee.com/sangamgarg"

internal const val HEADLINE = "Java Developer @TCS\nSoftware Engineer\nKotlin, Java, Spring Boot"
internal const val ABOUT =
        "Software engineer with 1+ years of experience in software development and with a strong foundation in computer science.\n" +
        "\n" +
        "Contributed to enterprise-level systems and backend services focused on reliability, security, and efficiency. Seeking to contribute to teams while growing my skills and gain practical experience.\n" +
        "I enjoy working in collaborative environments, adapting to new technologies, and turning complex ideas into effective digital solutions.\n" +
        "\n" +
        "Contact: 7210581614\n" +
        "\n" +
        "Email: sangamgarg17@gmail.com"

internal data class SocialLink(val title: String, val icon: DrawableResource, val url: String)

internal val socialLinks = listOf(
    SocialLink("GitHub", Res.drawable.github, "https://github.com/SangamGarg"),
    SocialLink("LinkedIn", Res.drawable.linkedin, "https://www.linkedin.com/in/sangam-garg-b81aaa165/"),
    SocialLink("Instagram", Res.drawable.insta, "https://instagram.com/sangamgarg19?igshid=OTk0YzhjMDVlZA=="),
    SocialLink("YouTube", Res.drawable.youtube, "https://www.youtube.com/@sangamgarg19/featured"),
    SocialLink("Medium", Res.drawable.medium, "https://medium.com/@sangamgarg17"),
)

internal enum class ProjectGroup(val title: String, val icon: DrawableResource) {
    ANDROID("Android", Res.drawable.android),
    FLUTTER("Flutter", Res.drawable.flutter),
    MERN("MERN", Res.drawable.mern),
}

internal data class Project(
    val group: ProjectGroup,
    val title: String,
    val icon: DrawableResource,
    val description: String,
    val url: String?,
)

internal val projects = listOf(
    Project(
        ProjectGroup.ANDROID, "QuoNote (personal project)", Res.drawable.quonote,
        "It is a simple and elegant app that allows users to write, save, and share their favorite quotes. You can also explore a vast collection of quotes from different categories and also download various images. You can add widgets to your home screen with your favorite quotes. Inspirational quotes at your fingertips. It helps to increase productivity.\n" +
        "This app is built using Android Studio IDE, Kotlin for the backend, Retrofit for API calls, Firebase for data storage and authentication, and XML for layout design. custom motion effects are used to create a polished user interface.\n" +
        "I created and published this project on the Google Play Store to enhance my Android development skills and gain real-world experience in app deployment. This hands-on experience has deepened my understanding of Android app development and its practical aspects, enriching my knowledge and skills in the field",
        "https://github.com/SangamGarg/QuoNoteApp",
    ),
    Project(
        ProjectGroup.ANDROID, "MusclePlay (fitness application)", Res.drawable.muscleplayicon,
        "Developing a fitness application with a comprehensive suite of fitness functionalities. Integrating standard features alongside innovative machine learning (ML) based fitness games, enhancing user engagement and retention. Implementing a personalized fitness chatbot.",
        "https://github.com/SangamGarg/MusclePlayApp",
    ),
    Project(
        ProjectGroup.ANDROID, "AR App", Res.drawable.ar,
        "This application revolutionizes the way kids visualize and learn things. Utilizing AR, the app displays animated animals, plants ,birds ,etc. with their respective sound and category. which will help kids to visualize the nature in their surrounding.\n" +
        "This app is built using Android Studio IDE, Kotlin for the backend, Firebase for data storage and authentication, and XML for layout design. Google ARCORE for AR implementation.",
        null,
    ),
    Project(
        ProjectGroup.ANDROID, "Indian Study Group (freelance)", Res.drawable.igllogo,
        "FREELANCE DEVELOPER – Remote Apr 2024 – June 2024\n" +
        "Java and Android Developer\n" +
        "\n" +
        "• Architected and developed a seat booking application, incorporating secure payments and QR check-ins, facilitating 100+ successful reservations within the first month of deployment across libraries and gyms.\n" +
        "\n" +
        "• Designed user flows and system architecture for a smooth user experience —boosted task efficiency by 25%.\n" +
        "\n" +
        "• Reduced check-in time by 50% through efficient QR scanning implementation.\n" +
        "\n" +
        "• Applied Clean Architecture, Design Patterns and Security Measures to create a scalable, testable, and maintainable codebase, and well-structured APIs that simplified frontend integration and reduced development effort.",
        "https://play.google.com/store/apps/details?id=com.indianstudygroup",
    ),
    Project(
        ProjectGroup.FLUTTER, "BMI App", Res.drawable.bmi,
        "This is my first project using flutter.I made this to explore the world of flutter.The \"BMI Calculator App using Flutter\" is a mobile application designed to help users calculate their Body Mass Index (BMI) quickly and easily. BMI is a measure of body fat based on an individual's weight and height. This app empowers users to monitor and understand their BMI, offering insights into their overall health status.",
        "https://github.com/SangamGarg/bmi_app_flutter",
    ),
    Project(
        ProjectGroup.MERN, "SocialSphere", Res.drawable.mernproject,
        "This application is an online platform used to build and develop relation between peoples and modified the way people communicate.\n" +
        "This website permit users to upload pics, upload multimedia content material  or alternate the profile and   sound of profiles , weblog posts , comments and sharing contact listing.Users can choose who can view, edit and add to their friend list ,and so on ,to preserve  their privacy on social media platform.\n" +
        "It provides ways to Users to interact online with people with similar interests for social purposes  Like, Dislike , Online comments ,digital photographs post submissions are all possible.",
        "https://github.com/SangamGarg/socialzone_mern",
    ),
)
    
internal enum class RecordGroup(val title: String, val icon: DrawableResource) {
    WORK("Work experience", Res.drawable.professional),
    TRAINING("Training & certificates", Res.drawable.education),
    ACHIEVEMENTS("Achievements", Res.drawable.achievement),
}

internal data class Record(
    val group: RecordGroup,
    val title: String,
    val description: String,
    val image: String,
)

internal val records = listOf(
    Record(
        RecordGroup.WORK, "Java Developer at Tata Consultancy Services",
        "TATA CONSULTANCY SERVICES\n" +
        "Mumbai, India May 2025 – Present\n" +
        "Java Developer: State Bank of India, CKYC (Central Know Your Customer) Project\n" +
        "\n" +
        "• Optimized customer account lookups, reducing repeated server calls by 40% and improving average response time by 30% during branch customer verification workflows.\n" +
        "\n" +
        "• Implemented SQL query optimization and indexing strategies that reduced data retrieval time by over 25%, improving the performance of high-volume extraction jobs.\n" +
        "\n" +
        "• Contributed to redundant code optimization and modularization, reducing maintenance overhead and improving code reusability.",
        "tcs.png",
    ),
    Record(
        RecordGroup.WORK, "Android Developer Intern at Talen Titan",
        "TALEN TITAN PRIVATE LIMITED\n" +
        "Remote Oct 2023 – Mar 2024\n" +
        "Android Developer Intern\n" +
        "\n" +
        "• Developed and enhanced Android app features by integrating external data sources and RESTful APIs, optimizing data management with in memory database, leading to a 30% improvement in data processing efficiency.\n" +
        "\n" +
        "• Implemented in-app ads that contributed to a 15% increase in app-generated revenue.\n" +
        "\n" +
        "• Diagnosed and resolved software bugs, performance issues, and performed debugging to ensure high-quality performance, delivering interactive and user-friendly interfaces.",
        "androidinterntalentitan.png",
    ),
    Record(
        RecordGroup.TRAINING, "Android App Development",
        "Successfully completed a 8 weeks online certified training on Android App Development. The training consisted of Introduction to Android, World of Kotlin, Android Kick-Off, Higher Order Functionalities, and The Final Project modules.",
        "androidc.png",
    ),
    Record(
        RecordGroup.TRAINING, "Cybersecurity Essentials",
        "Describe the tactics, techniques and procedures used by cyber criminals. Describe the principles of confidentiality, integrity, and availability as they relate to date states and cybersecurity\n" +
        "\n" +
        "countermeasures Describe technologies, products and procedures used to protect confidentiality, ensure integrity and provide high\n" +
        "\n" +
        "Explain how cybersecurity professionals use technologies, processes and procedures to defend all components of the network",
        "cyberessential.png",
    ),
    Record(
        RecordGroup.TRAINING, "Introduction to Cybersecurity",
        "Explain the basics of being safe online, including what cybersecurity and its potential impact.\n" +
        "\n" +
        "Explain the most common cyber threats, attacks, and vulnerabilities. Explain how to protect oneself while onine.\n" +
        "\n" +
        "Explain how organizations can protect their operations against these attacks Access a variety of information and resources to explore the different career options in cybersecurity",
        "cyberintro.png",
    ),
    Record(
        RecordGroup.TRAINING, "Python Basics",
        "This is a python basics course. It is an online non_credit course authorized by University Of Michigan and offered through Coursera",
        "python.png",
    ),
    Record(
        RecordGroup.TRAINING, "Full Stack MERN",
        "It was a one month internship program where I was trained in MERN and henceforth given a project of my own choice to be completed within deadline in MERN .",
        "mernc.jpeg",
    ),
    Record(
        RecordGroup.TRAINING, "TPC Global",
        "This was a 80 hrs Training",
        "tpcglobal.jpg",
    ),
    Record(
        RecordGroup.TRAINING, "Flutter and Dart",
        "Completed \"Learn Flutter & Dart to Build iOS & Android Apps\" on Udemy. Mastered Flutter and Dart for cross-platform app development.",
        "flutterc.png",
    ),
    Record(
        RecordGroup.ACHIEVEMENTS, "Silver medal in district netball",
        "Our team achieved a notable accomplishment by securing the silver medal two times consecutively in district-level netball competitions, which featured a competitive field of ten participating teams. This consistent success underscores our dedication, teamwork and challenging competitive environment.",
        "netball.jpeg",
    ),
    Record(
        RecordGroup.ACHIEVEMENTS, "Gold medal in movie making",
        "Our team of three secured first place in a college movie-making contest featuring over 20 teams. Our win highlights our creative teamwork and filmmaking prowess.",
        "moviemaking.jpeg",
    ),
    Record(
        RecordGroup.ACHIEVEMENTS, "Gold in Best Out of Waste — Innovation and Entrepreneurship",
        "Our team of Two secured first place in a college over 20 teams. Our win highlights our creative teamwork and entrepreneurship prowess.",
        "biotech.jpeg",
    ),
)

internal data class Gallery(
    val title: String,
    val pages: List<String>,
    val pdf: String? = null,
)

internal val curriculumVitae = Gallery(
    "CV", listOf("cv1.jpg", "cv2.jpg", "cv3.jpg"),
    "https://firebasestorage.googleapis.com/v0/b/sangamportfolio-60a25.appspot.com/o/SANGAMCV.pdf?alt=media&token=4843c915-7d4f-4e3c-b369-154c6773e9aa",
)
internal val resume = Gallery(
    "Resume", listOf("sangamresume.jpg"),
    "https://firebasestorage.googleapis.com/v0/b/sangamportfolio-60a25.appspot.com/o/SangamGargResume.pdf?alt=media&token=acef58e6-648b-49cf-95fe-df2148845b5d",
)
internal val sketches = Gallery(
    "Sketches",
    listOf(
        "sketch1.jpg", "sketch2.jpg", "sketch3.jpeg", "sketch4.jpg", "sketch5.jpeg",
        "sketch6.jpg", "sketch7.jpg", "sketch8.jpg", "sketch9.jpg", "sketch10.jpg", "sketch11.jpg",
    ),
)
