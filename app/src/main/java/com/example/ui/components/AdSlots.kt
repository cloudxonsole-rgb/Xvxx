package com.example.ui.components

import android.view.LayoutInflater
import android.view.View
import android.widget.Button as AndroidButton
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.RemoteAppConfig
import com.example.ui.theme.WarmAmber
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

enum class BannerPosition {
    TOP,
    BOTTOM
}

private data class AdCreative(
    val title: String,
    val subtitle: String,
    val ctaText: String,
    val rating: String,
    val icon: ImageVector,
    val accentStart: Color,
    val accentEnd: Color
)

private val BannerCreatives = listOf(
    AdCreative(
        title = "Ultra 4K Stream & Clip Explorer",
        subtitle = "Fast web discovery · Zero buffering",
        ctaText = "Open",
        rating = "4.8",
        icon = Icons.Rounded.Hd,
        accentStart = Color(0xFFFF3B6B),
        accentEnd = Color(0xFFFF7A59)
    ),
    AdCreative(
        title = "Smart Cloud Media Organizer",
        subtitle = "Keep HD clips sorted & ready offline",
        ctaText = "Explore",
        rating = "4.9",
        icon = Icons.Rounded.CloudQueue,
        accentStart = Color(0xFF00D4FF),
        accentEnd = Color(0xFF3A7BFF)
    ),
    AdCreative(
        title = "Studio Audio & MP3 Extractor",
        subtitle = "Crystal-clear sound from any video",
        ctaText = "Try Now",
        rating = "4.7",
        icon = Icons.Rounded.Headphones,
        accentStart = Color(0xFF9B5CFF),
        accentEnd = Color(0xFFFF3B6B)
    ),
    AdCreative(
        title = "Turbo Web Video Browser",
        subtitle = "Instant page load in Chrome Custom Tabs",
        ctaText = "Visit",
        rating = "4.8",
        icon = Icons.Rounded.Bolt,
        accentStart = Color(0xFF00D4FF),
        accentEnd = Color(0xFF22D38B)
    )
)

private val NativeCreatives = listOf(
    AdCreative(
        title = "CinemaFlow HD Video Hub",
        subtitle = "Stream & discover trending 4K reels, movies, and creator shorts fast.",
        ctaText = "Visit Now",
        rating = "4.9",
        icon = Icons.Rounded.MovieFilter,
        accentStart = Color(0xFFFF3B6B),
        accentEnd = Color(0xFF8C4DFF)
    ),
    AdCreative(
        title = "PulseBoost Turbo Saver",
        subtitle = "Multi-thread acceleration & smart bandwidth saver for HD clips.",
        ctaText = "Open Link",
        rating = "4.8",
        icon = Icons.Rounded.Bolt,
        accentStart = Color(0xFF00D4FF),
        accentEnd = Color(0xFF2563EB)
    ),
    AdCreative(
        title = "HiFi Audio & Reel Studio",
        subtitle = "Convert music videos into clean offline playlists with one tap.",
        ctaText = "Explore",
        rating = "4.7",
        icon = Icons.Rounded.AutoAwesome,
        accentStart = Color(0xFFFF9F43),
        accentEnd = Color(0xFFFF3B6B)
    ),
    AdCreative(
        title = "QuickWeb Safe Browser",
        subtitle = "Browse faster with lightweight Chrome Custom Tabs integration.",
        ctaText = "Launch",
        rating = "4.9",
        icon = Icons.Rounded.Hd,
        accentStart = Color(0xFF22D38B),
        accentEnd = Color(0xFF00D4FF)
    )
)

/**
 * Real Google Mobile Ads SDK Anchored Adaptive Banner Ad bar.
 * Controlled remotely by `ads_enabled`, `banner_ad_enabled`, and `banner_ad_unit_id`.
 * Renders a sleek Velvet Cinema fallback banner while loading or offline so layout never flickers.
 */
@Composable
fun RemoteBannerAdBar(
    config: RemoteAppConfig,
    position: BannerPosition,
    slotIndex: Int = 0,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!config.isBannerActive) return
    val creative = BannerCreatives[slotIndex.coerceAtLeast(0) % BannerCreatives.size]

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF101524))
            .semantics {
                contentDescription = "Google Banner Ad ${position.name} Unit ${config.bannerAdUnitId}"
            }
            .testTag("remote_banner_ad_${position.name.lowercase()}")
    ) {
        if (position == BannerPosition.BOTTOM) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            )
        }

        key(config.bannerAdUnitId) {
            var adLoaded by remember { mutableStateOf(false) }
            var adViewRef by remember { mutableStateOf<AdView?>(null) }

            DisposableEffect(config.bannerAdUnitId) {
                onDispose {
                    adViewRef?.destroy()
                    adViewRef = null
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                val adWidthDp = maxWidth.value.toInt().coerceAtLeast(320)

                if (!adLoaded) {
                    BannerFallbackContent(
                        creative = creative,
                        onClick = { onOpenUrl(config.actionButtonUrl) }
                    )
                }

                AndroidView(
                    factory = { ctx ->
                        AdView(ctx).apply {
                            adUnitId = config.bannerAdUnitId
                            setAdSize(
                                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, adWidthDp)
                            )
                            adListener = object : AdListener() {
                                override fun onAdLoaded() {
                                    adLoaded = true
                                }

                                override fun onAdFailedToLoad(error: LoadAdError) {
                                    adLoaded = false
                                }
                            }
                            loadAd(AdRequest.Builder().build())
                            adViewRef = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (adLoaded) 1f else 0f)
                )
            }
        }

        if (position == BannerPosition.TOP) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun BannerFallbackContent(
    creative: AdCreative,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(listOf(creative.accentStart, creative.accentEnd))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = creative.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = WarmAmber,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.ad_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1A1200),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = creative.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = creative.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Surface(
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                shape = RoundedCornerShape(999.dp)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = creative.ctaText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

/**
 * Real Google Mobile Ads SDK Medium Rectangle Ad (300×250 MREC).
 * Controlled remotely by `ads_enabled`, `mrec_ad_enabled`, and `mrec_ad_unit_id`.
 */
@Composable
fun RemoteMediumRectangleAdCard(
    config: RemoteAppConfig,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!config.isMrecActive) return

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF141B2E),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.72f),
                shape = RoundedCornerShape(20.dp)
            )
            .semantics {
                contentDescription = "Google Medium Rectangle Ad 300x250 Unit ${config.mrecAdUnitId}"
            }
            .testTag("remote_mrec_ad_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = WarmAmber,
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.ad_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1A1200),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sponsored · Medium Rectangle (300×250)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Sponsored ad information",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(14.dp)
                )
            }

            key(config.mrecAdUnitId) {
                var mrecLoaded by remember { mutableStateOf(false) }
                var mrecViewRef by remember { mutableStateOf<AdView?>(null) }

                DisposableEffect(config.mrecAdUnitId) {
                    onDispose {
                        mrecViewRef?.destroy()
                        mrecViewRef = null
                    }
                }

                Box(
                    modifier = Modifier
                        .width(300.dp)
                        .height(250.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0E1322)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!mrecLoaded) {
                        MrecFallbackCard(
                            onClick = { onOpenUrl(config.actionButtonUrl) }
                        )
                    }

                    AndroidView(
                        factory = { ctx ->
                            AdView(ctx).apply {
                                adUnitId = config.mrecAdUnitId
                                setAdSize(AdSize.MEDIUM_RECTANGLE)
                                adListener = object : AdListener() {
                                    override fun onAdLoaded() {
                                        mrecLoaded = true
                                    }

                                    override fun onAdFailedToLoad(error: LoadAdError) {
                                        mrecLoaded = false
                                    }
                                }
                                loadAd(AdRequest.Builder().build())
                                mrecViewRef = this
                            }
                        },
                        modifier = Modifier
                            .width(300.dp)
                            .height(250.dp)
                            .alpha(if (mrecLoaded) 1f else 0f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MrecFallbackCard(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(300.dp)
            .height(250.dp)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFFF3B6B).copy(alpha = 0.16f),
                        Color(0xFF141B2E),
                        Color(0xFF00D4FF).copy(alpha = 0.16f)
                    )
                )
            )
            .clickable(onClick = onClick)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFF3B6B), Color(0xFF00D4FF))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MovieFilter,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "CinemaStream 4K Hub",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Discover ultra-fast HD reels, trailers & creator highlights in Chrome Custom Tabs.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("mrec_ad_fallback_cta")
        ) {
            Text(
                text = "Explore Now",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Real Google Mobile Ads SDK Native Ad Card (AdLoader + NativeAdView).
 * Controlled remotely by `ads_enabled`, `native_ad_enabled`, and `native_ad_unit_id`.
 * Supports standard/compact mode and Medium Rectangle (300×250 style) mode for onboarding screens.
 */
@Composable
fun RemoteNativeAdCard(
    config: RemoteAppConfig,
    slotIndex: Int = 0,
    compact: Boolean = false,
    mediumRectangle: Boolean = false,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!config.isNativeActive) return
    val context = LocalContext.current
    val creative = NativeCreatives[slotIndex.coerceAtLeast(0) % NativeCreatives.size]

    var loadedNativeAd by remember(config.nativeAdUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(config.nativeAdUnitId) {
        onDispose {
            loadedNativeAd?.destroy()
            loadedNativeAd = null
        }
    }

    LaunchedEffect(config.nativeAdUnitId) {
        val loader = AdLoader.Builder(context, config.nativeAdUnitId)
            .forNativeAd { ad ->
                loadedNativeAd?.destroy()
                loadedNativeAd = ad
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    // Fallback UI remains displayed cleanly
                }
            })
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()
        loader.loadAd(AdRequest.Builder().build())
    }

    val cardModifier = if (mediumRectangle) {
        modifier
            .fillMaxWidth()
            .height(250.dp)
    } else {
        modifier.fillMaxWidth()
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF161D31),
        tonalElevation = 2.dp,
        modifier = cardModifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f),
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .semantics {
                contentDescription = if (mediumRectangle) {
                    "Google Medium Rectangle Native Ad Unit ${config.nativeAdUnitId}"
                } else {
                    "Google Native Ad Unit ${config.nativeAdUnitId}"
                }
            }
            .testTag(if (mediumRectangle) "remote_native_mrec_ad_card" else "remote_native_ad_card")
    ) {
        val ad = loadedNativeAd
        if (ad != null) {
            val layoutRes = if (mediumRectangle) {
                R.layout.ad_native_mrec_vidpulse
            } else {
                R.layout.ad_native_vidpulse
            }
            AndroidView(
                factory = { ctx ->
                    LayoutInflater.from(ctx)
                        .inflate(layoutRes, null) as NativeAdView
                },
                update = { nativeAdView ->
                    bindNativeAdView(
                        adView = nativeAdView,
                        nativeAd = ad,
                        compact = compact,
                        alwaysShowMedia = mediumRectangle
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        } else if (mediumRectangle) {
            NativeMediumRectangleFallbackContent(
                creative = creative,
                onClick = { onOpenUrl(config.actionButtonUrl) }
            )
        } else {
            NativeFallbackContent(
                creative = creative,
                compact = compact,
                onClick = { onOpenUrl(config.actionButtonUrl) }
            )
        }
    }
}

private fun bindNativeAdView(
    adView: NativeAdView,
    nativeAd: NativeAd,
    compact: Boolean,
    alwaysShowMedia: Boolean = false
) {
    val headlineView = adView.findViewById<TextView>(R.id.ad_headline)
    val bodyView = adView.findViewById<TextView>(R.id.ad_body)
    val ctaView = adView.findViewById<AndroidButton>(R.id.ad_call_to_action)
    val iconView = adView.findViewById<ImageView>(R.id.ad_app_icon)
    val starView = adView.findViewById<RatingBar>(R.id.ad_stars)
    val advertiserView = adView.findViewById<TextView>(R.id.ad_advertiser)
    val mediaView = adView.findViewById<MediaView>(R.id.ad_media)

    adView.headlineView = headlineView
    adView.bodyView = bodyView
    adView.callToActionView = ctaView
    adView.iconView = iconView
    adView.starRatingView = starView
    adView.advertiserView = advertiserView
    adView.mediaView = mediaView

    headlineView.text = nativeAd.headline.orEmpty()

    if (nativeAd.body.isNullOrBlank()) {
        bodyView.visibility = View.GONE
    } else {
        bodyView.visibility = View.VISIBLE
        bodyView.maxLines = if (compact || alwaysShowMedia) 1 else 2
        bodyView.text = nativeAd.body
    }

    if (nativeAd.callToAction.isNullOrBlank()) {
        ctaView.visibility = View.GONE
    } else {
        ctaView.visibility = View.VISIBLE
        ctaView.text = nativeAd.callToAction
    }

    val iconDrawable = nativeAd.icon?.drawable
    if (iconDrawable == null) {
        iconView.visibility = View.GONE
    } else {
        iconView.visibility = View.VISIBLE
        iconView.setImageDrawable(iconDrawable)
    }

    val stars = nativeAd.starRating
    if (stars == null || stars <= 0.0) {
        starView.visibility = View.GONE
    } else {
        starView.visibility = View.VISIBLE
        starView.rating = stars.toFloat()
    }

    advertiserView.text = nativeAd.advertiser?.takeIf { it.isNotBlank() } ?: "Sponsored"

    if ((alwaysShowMedia || !compact) && nativeAd.mediaContent != null) {
        mediaView.visibility = View.VISIBLE
        mediaView.mediaContent = nativeAd.mediaContent
    } else {
        mediaView.visibility = View.GONE
    }

    adView.setNativeAd(nativeAd)
}

@Composable
private fun NativeMediumRectangleFallbackContent(
    creative: AdCreative,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clickable(onClick = onClick)
            .background(
                Brush.linearGradient(
                    listOf(
                        creative.accentStart.copy(alpha = 0.14f),
                        Color(0xFF161D31),
                        creative.accentEnd.copy(alpha = 0.12f)
                    )
                )
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header Row: Icon + Headline + Ad Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(listOf(creative.accentStart, creative.accentEnd))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = creative.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = creative.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = WarmAmber,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.ad_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1A1200),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.sponsored_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = WarmAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${creative.rating} · Free",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Sponsored ad information",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(15.dp)
            )
        }

        // Center Medium Rectangle Native Media Visual
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            creative.accentStart.copy(alpha = 0.28f),
                            Color(0xFF0E1424),
                            creative.accentEnd.copy(alpha = 0.28f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(creative.accentStart, creative.accentEnd))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = creative.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = creative.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Full-Width Native CTA Button
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .testTag("native_mrec_ad_cta_button")
        ) {
            Text(
                text = creative.ctaText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun NativeFallbackContent(
    creative: AdCreative,
    compact: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                Brush.linearGradient(
                    listOf(
                        creative.accentStart.copy(alpha = 0.14f),
                        Color(0xFF161D31),
                        creative.accentEnd.copy(alpha = 0.10f)
                    )
                )
            )
            .padding(horizontal = 13.dp, vertical = if (compact) 10.dp else 13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = WarmAmber,
                    shape = RoundedCornerShape(5.dp)
                ) {
                    Text(
                        text = stringResource(R.string.ad_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1A1200),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.sponsored_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = WarmAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${creative.rating} · Free",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Sponsored ad information",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(15.dp)
            )
        }

        Spacer(modifier = Modifier.height(if (compact) 8.dp else 10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 46.dp else 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(creative.accentStart, creative.accentEnd)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = creative.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = creative.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = creative.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("native_ad_cta_button")
            ) {
                Text(
                    text = creative.ctaText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
