package com.example.ui.onboarding

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.vector.ImageVector

data class OnboardingOption(
    val value: String,
    val label: String,
    val subtitle: String,
    val badge: String = ""
)

data class OnboardingStepSpec(
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isMultiSelect: Boolean = false,
    val options: List<OnboardingOption> = emptyList()
)

object OnboardingCatalog {
    val steps: List<OnboardingStepSpec> = listOf(
        OnboardingStepSpec(
            stepNumber = 1,
            title = "Choose Your Language",
            subtitle = "अपनी भाषा चुनें · Select your preferred interface language",
            icon = Icons.Rounded.Language,
            options = listOf(
                OnboardingOption("English", "English", "Global Default", "EN"),
                OnboardingOption("Hindi", "हिन्दी (Hindi)", "भारत · India", "HI"),
                OnboardingOption("Spanish", "Español", "España & LATAM", "ES"),
                OnboardingOption("Arabic", "العربية", "MENA Region", "AR"),
                OnboardingOption("Portuguese", "Português", "Brasil & Portugal", "PT"),
                OnboardingOption("French", "Français", "France & Global", "FR"),
                OnboardingOption("Indonesian", "Bahasa Indonesia", "Indonesia", "ID"),
                OnboardingOption("Bengali", "বাংলা (Bengali)", "India & Bangladesh", "BN"),
                OnboardingOption("Tamil", "தமிழ் (Tamil)", "South India", "TA"),
                OnboardingOption("Turkish", "Türkçe", "Türkiye", "TR")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 2,
            title = "What Videos Do You Download?",
            subtitle = "Pick one or more categories to personalize your downloader",
            icon = Icons.Rounded.Category,
            isMultiSelect = true,
            options = listOf(
                OnboardingOption("Short Reels & Clips", "Short Reels & Clips", "Vertical & trending clips", "HOT"),
                OnboardingOption("Movies & Series", "Movies & Series", "Full-length HD cinema", "HD"),
                OnboardingOption("Music & Concerts", "Music & Concerts", "MP4 video & MP3 audio", "MP3"),
                OnboardingOption("Gaming Streams", "Gaming & Esports", "60fps gameplay replays", "60FPS"),
                OnboardingOption("Education & Tutorials", "Education & Courses", "Offline study lectures", "LEARN"),
                OnboardingOption("Sports Highlights", "Sports Highlights", "Match goals & recaps", "LIVE"),
                OnboardingOption("Comedy & Vlogs", "Comedy & Vlogs", "Daily creator entertainment", "FUN"),
                OnboardingOption("Tech & Podcasts", "Tech & Podcasts", "Reviews & long talks", "PRO")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 3,
            title = "Preferred Video Sources",
            subtitle = "Where do you usually find videos to save offline?",
            icon = Icons.Rounded.VideoLibrary,
            options = listOf(
                OnboardingOption("Direct Web Links", "Direct Web Links", "Paste MP4 / WebM URLs directly", "URL"),
                OnboardingOption("Social Clips & Reels", "Social Clips & Reels", "Quick share-sheet short videos", "FAST"),
                OnboardingOption("Creator Channels", "Indie Creator Channels", "Vlogs, tutorials & podcasts", "CREATOR"),
                OnboardingOption("Educational Portals", "Educational Portals", "Course lectures & study clips", "EDU"),
                OnboardingOption("Live Replay Archives", "Live Replay Archives", "Saved stream recordings", "STREAM"),
                OnboardingOption("Documentary Hubs", "Documentary Hubs", "Long-form cinema & docs", "DOC")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 4,
            title = "Select Your Age Group",
            subtitle = "Helps tailor content discovery and smart defaults",
            icon = Icons.Rounded.Cake,
            options = listOf(
                OnboardingOption("Under 18", "Under 18", "Teen & student mode", "13-17"),
                OnboardingOption("18-24", "18 – 24", "College & young creators", "18-24"),
                OnboardingOption("25-34", "25 – 34", "Most popular profile", "25-34"),
                OnboardingOption("35-44", "35 – 44", "Balanced HD & audio", "35-44"),
                OnboardingOption("45-54", "45 – 54", "Clean large-text layout", "45-54"),
                OnboardingOption("55+", "55+", "Simple one-tap controls", "55+")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 5,
            title = "Tell Us Your Gender",
            subtitle = "Optional personalization for trending categories",
            icon = Icons.Rounded.Person,
            options = listOf(
                OnboardingOption("Male", "Male", "Personalized creator feeds", "M"),
                OnboardingOption("Female", "Female", "Personalized creator feeds", "F"),
                OnboardingOption("Non-binary", "Non-binary", "Inclusive discovery mix", "NB"),
                OnboardingOption("Prefer not to say", "Prefer not to say", "Neutral universal layout", "SKIP")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 6,
            title = "Choose Your Country",
            subtitle = "Optimizes regional CDN routing & trending language",
            icon = Icons.Rounded.Public,
            options = listOf(
                OnboardingOption("India", "India (भारत)", "South Asia CDN", "IN"),
                OnboardingOption("United States", "United States", "North America CDN", "US"),
                OnboardingOption("United Kingdom", "United Kingdom", "Europe West CDN", "UK"),
                OnboardingOption("UAE", "United Arab Emirates", "Middle East CDN", "AE"),
                OnboardingOption("Brazil", "Brazil", "South America CDN", "BR"),
                OnboardingOption("Indonesia", "Indonesia", "Southeast Asia CDN", "ID"),
                OnboardingOption("Germany", "Germany", "Central Europe CDN", "DE"),
                OnboardingOption("Canada", "Canada", "North America CDN", "CA"),
                OnboardingOption("Japan", "Japan", "East Asia CDN", "JP"),
                OnboardingOption("Australia", "Australia", "Oceania CDN", "AU")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 7,
            title = "Default Video Quality",
            subtitle = "Pre-selects your favorite resolution for one-tap downloads",
            icon = Icons.Rounded.HighQuality,
            options = listOf(
                OnboardingOption("4K Ultra HD (2160p)", "4K Ultra HD (2160p)", "Cinema clarity · Largest file size", "4K"),
                OnboardingOption("Full HD (1080p)", "Full HD (1080p)", "Crisp balance of speed & clarity", "1080p"),
                OnboardingOption("HD Ready (720p)", "HD Ready (720p)", "Fast download & great mobile view", "720p"),
                OnboardingOption("Data Saver (480p)", "Data Saver (480p)", "Compact size for mobile data", "480p"),
                OnboardingOption("Audio Only (MP3)", "Audio Only (MP3)", "Extract lightweight audio tracks", "MP3")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 8,
            title = "Network & Data Policy",
            subtitle = "Control when VidPulse starts downloading large files",
            icon = Icons.Rounded.Wifi,
            options = listOf(
                OnboardingOption("Wi-Fi + 5G/4G", "Wi-Fi + 5G/4G", "Download anytime at full speed", "ANY"),
                OnboardingOption("Wi-Fi Only", "Wi-Fi Only", "Protect your mobile data plan", "WIFI"),
                OnboardingOption("Ask Over 100 MB", "Ask Before >100 MB", "Smart data-guard confirmation", "SMART")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 9,
            title = "Subtitles & Audio Tracks",
            subtitle = "How should VidPulse handle captions when available?",
            icon = Icons.Rounded.Subtitles,
            options = listOf(
                OnboardingOption("Auto Match Language", "Auto Match App Language", "Follows your Step 1 language", "AUTO"),
                OnboardingOption("English Subtitles", "English Captions (CC)", "Always include English CC", "EN"),
                OnboardingOption("Hindi Subtitles", "हिन्दी Captions (CC)", "Prefer Hindi subtitles", "HI"),
                OnboardingOption("Dual Audio + CC", "Dual Audio + Subtitles", "Keep original + translated audio", "DUAL"),
                OnboardingOption("No Subtitles", "Video Only (No CC)", "Clean minimal file size", "OFF")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 10,
            title = "Vault Storage Style",
            subtitle = "Choose how saved videos are organized in Downloads/VidPulse",
            icon = Icons.Rounded.FolderSpecial,
            options = listOf(
                OnboardingOption("Auto-Sort Category Folders", "Auto-Sort by Category", "Separate folders for Music, Reels, Movies", "AUTO"),
                OnboardingOption("Single Quick-Access Vault", "Single Quick Vault", "Everything in one timeline list", "FAST"),
                OnboardingOption("Cloud Metadata Sync", "Cloud Metadata Sync", "Keep download history across devices", "CLOUD"),
                OnboardingOption("Compact Storage Saver", "Compact Storage Mode", "Prefer compressed MP4 containers", "LITE")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 11,
            title = "Download Engine Speed",
            subtitle = "Pick your preferred background acceleration profile",
            icon = Icons.Rounded.Bolt,
            options = listOf(
                OnboardingOption("Turbo Multi-Thread", "Turbo Multi-Thread", "Maximum throughput for big HD files", "3X"),
                OnboardingOption("Balanced Background", "Balanced Background", "Smooth download while multitasking", "2X"),
                OnboardingOption("Battery Saver Queue", "Battery Saver Queue", "One file at a time, minimal power", "ECO")
            )
        ),
        OnboardingStepSpec(
            stepNumber = 12,
            title = "Your VidPulse Is Ready!",
            subtitle = "Review your personalized setup & jump straight into downloading",
            icon = Icons.Rounded.RocketLaunch
        )
    )
}
