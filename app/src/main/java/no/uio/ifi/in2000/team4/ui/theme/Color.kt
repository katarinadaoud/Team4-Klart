package no.uio.ifi.in2000.team4.ui.theme

import androidx.compose.ui.graphics.Color

// ---- Light scheme (seeded from the home-screen sky-blue palette) ----
val Primary = Color(0xFF0579CB)              // Blue600 — same as sky gradient
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFCDE5FF)
val OnPrimaryContainer = Color(0xFF001D32)

val Secondary = Color(0xFF4F606E)            // cool blue-grey
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = Color(0xFFDBE9FF)
val OnSecondaryContainer = Color(0xFF1873E4)

val Tertiary = Color(0xFF006874)             // teal accent (echoes tempBar teal)
val OnTertiary = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFF97F0FF)
val OnTertiaryContainer = Color(0xFF001F24)

val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

val Background = Color(0xFFFFFFFF)
val OnBackground = Color(0xFF1A1C1E)
val Surface = Color(0xFFF8F9FB)
val OnSurface = Color(0xFF1A1C1E)
val SurfaceVariant = Color(0xFFDFE3EB)
val OnSurfaceVariant = Color(0xFF43474E)
val SurfaceTint = Primary

val SurfaceContainerLowest = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFFF2F4F7)
val SurfaceContainer = Color(0xFFECEFF3)
val SurfaceContainerHigh = Color(0xFFE6E9EE)
val SurfaceContainerHighest = Color(0xFFE0E4E9)

val Outline = Color(0xFF73777F)
val OutlineVariant = Color(0xFFC3C7CF)

val InverseSurface = Color(0xFF2F3134)
val InverseOnSurface = Color(0xFFF0F1F4)
val InversePrimary = Color(0xFF99C9F2)

// ---- Dark scheme (seeded from #170F3A deep base + #2D4160 elevated slate) ----
val PrimaryDark = Color(0xFFA4C8FF)
val OnPrimaryDark = Color(0xFF00305D)
val PrimaryContainerDark = Color(0xFF1F4A85)
val OnPrimaryContainerDark = Color(0xFFD3E3FF)

val SecondaryDark = Color(0xFFB7C5DA)
val OnSecondaryDark = Color(0xFF21314A)

val SecondaryContainerDark = Color(0xFF1E2A63)            // ← elevated slate
val OnSecondaryContainerDark = Color(0xFF54A0FF)

val TertiaryDark = Color(0xFF4FD8EB)
val OnTertiaryDark = Color(0xFF00363D)
val TertiaryContainerDark = Color(0xFF004F58)
val OnTertiaryContainerDark = Color(0xFF97F0FF)

val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

val BackgroundDark = Color(0xFF0B1235)                    // ← deep base
val OnBackgroundDark = Color(0xFFE2E2EC)
val SurfaceDark = Color(0xFF170F3A)                       // ← deep base
val OnSurfaceDark = Color(0xFFE2E2EC)
val SurfaceVariantDark = Color(0xFF2D4160)                // ← elevated slate
val OnSurfaceVariantDark = Color(0xFFC5C9D5)
val SurfaceTintDark = PrimaryDark

// Tonal ladder interpolated #170F3A → #2D4160 across M3 elevation levels
val SurfaceContainerLowestDark = Color(0xFF100828)
val SurfaceContainerLowDark = Color(0xFF1A1442)
val SurfaceContainerDark = Color(0xFF1F1A47)
val SurfaceContainerHighDark = Color(0xFF252750)
val SurfaceContainerHighestDark = Color(0xFF2D4160)       // ← elevated slate

val OutlineDark = Color(0xFF8B92A4)
val OutlineVariantDark = Color(0xFF3F4961)

val InverseSurfaceDark = Color(0xFFE2E2EC)
val InverseOnSurfaceDark = Color(0xFF2F3134)
val InversePrimaryDark = Primary
