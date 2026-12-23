package com.example.data.astronomy

import com.example.data.model.DataSourceBadge
import com.example.data.model.PlanetEphemeris
import com.example.data.model.SpaceEventItem
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Low-precision JPL/Standish J2000 Keplerian ephemeris solver.
 * Computes heliocentric and geocentric positions, distances, phase illumination,
 * elongation, retrograde motion, constellation, and approximate visibility on-device.
 * Clearly labeled as CALCULATED (not live telescope telemetry).
 */
object AstronomyEngine {

    private data class OrbitalElements(
        val id: String,
        val name: String,
        val subtitle: String,
        val colorHex: Long,
        val radiusKm: Double,
        val a0: Double, val aDot: Double,         // semi-major axis (AU, AU/century)
        val e0: Double, val eDot: Double,         // eccentricity
        val i0: Double, val iDot: Double,         // inclination (deg)
        val l0: Double, val lDot: Double,         // mean longitude (deg)
        val wBar0: Double, val wBarDot: Double,   // longitude of perihelion (deg)
        val omega0: Double, val omegaDot: Double, // longitude of ascending node (deg)
        val absMag: Double,
        val isDwarf: Boolean,
        val highlights: List<String>
    )

    // JPL Approximate Positions of the Planets (1800–2050 AD) + Pluto mean elements
    private val EARTH_ELEMENTS = OrbitalElements(
        id = "earth", name = "Earth", subtitle = "The Blue Marble",
        colorHex = 0xFF38BDF8, radiusKm = 6371.0,
        a0 = 1.00000261, aDot = 0.00000562,
        e0 = 0.01671123, eDot = -0.00004392,
        i0 = -0.00001531, iDot = -0.01294668,
        l0 = 100.46457166, lDot = 35999.37244981,
        wBar0 = 102.93768193, wBarDot = 0.32327364,
        omega0 = 0.0, omegaDot = 0.0,
        absMag = -3.99, isDwarf = false,
        highlights = listOf(
            "Only known world with liquid surface oceans and active life",
            "Axial tilt of 23.44° drives seasonal cycles and eclipses",
            "Protects life with a dipolar magnetosphere deflecting solar wind"
        )
    )

    private val BODIES = listOf(
        OrbitalElements(
            id = "mercury", name = "Mercury", subtitle = "Swift Inner World",
            colorHex = 0xFFA1A1AA, radiusKm = 2439.7,
            a0 = 0.38709927, aDot = 0.00000037,
            e0 = 0.20563593, eDot = 0.00001906,
            i0 = 7.00497902, iDot = -0.00594749,
            l0 = 252.25032350, lDot = 149472.67411175,
            wBar0 = 77.45779628, wBarDot = 0.16047689,
            omega0 = 48.33076593, omegaDot = -0.12534081,
            absMag = -0.6, isDwarf = false,
            highlights = listOf(
                "Completes one orbit around the Sun in just 88 Earth days",
                "Best observed near greatest elongation shortly after sunset or before dawn",
                "Target of ESA/JAXA's BepiColombo mission arriving in Mercury orbit"
            )
        ),
        OrbitalElements(
            id = "venus", name = "Venus", subtitle = "Morning & Evening Star",
            colorHex = 0xFFFDE68A, radiusKm = 6051.8,
            a0 = 0.72333566, aDot = 0.00000390,
            e0 = 0.00677672, eDot = -0.00004107,
            i0 = 3.39467605, iDot = -0.00078890,
            l0 = 181.97909950, lDot = 58517.81538729,
            wBar0 = 131.60246718, wBarDot = 0.00268329,
            omega0 = 76.67984255, omegaDot = -0.27769418,
            absMag = -4.47, isDwarf = false,
            highlights = listOf(
                "Brightest natural night-sky object after the Moon",
                "Dense CO₂ atmosphere causes a runaway greenhouse effect (~465°C)",
                "Shows Moon-like phases through small binoculars or telescopes"
            )
        ),
        EARTH_ELEMENTS,
        OrbitalElements(
            id = "mars", name = "Mars", subtitle = "The Red Planet",
            colorHex = 0xFFF97316, radiusKm = 3389.5,
            a0 = 1.52371034, aDot = 0.00001847,
            e0 = 0.09339410, eDot = 0.00007882,
            i0 = 1.84969142, iDot = -0.00813131,
            l0 = -4.55343205, lDot = 19140.30268499,
            wBar0 = -23.94362959, wBarDot = 0.44441088,
            omega0 = 49.55953891, omegaDot = -0.29257343,
            absMag = -1.52, isDwarf = false,
            highlights = listOf(
                "Home to Olympus Mons, the largest volcano in the solar system",
                "Actively explored by NASA Perseverance & Curiosity rovers",
                "Opposition occurs roughly every 26 months, giving peak brightness"
            )
        ),
        OrbitalElements(
            id = "jupiter", name = "Jupiter", subtitle = "Gas Giant King",
            colorHex = 0xFFFBBF24, radiusKm = 69911.0,
            a0 = 5.20288700, aDot = -0.00011607,
            e0 = 0.04838624, eDot = -0.00013253,
            i0 = 1.30439695, iDot = -0.00183714,
            l0 = 34.39644051, lDot = 3034.74612775,
            wBar0 = 14.72847983, wBarDot = 0.21252668,
            omega0 = 100.47390909, omegaDot = 0.20469106,
            absMag = -9.4, isDwarf = false,
            highlights = listOf(
                "Largest planet with more than twice the mass of all others combined",
                "Four Galilean moons (Io, Europa, Ganymede, Callisto) visible in binoculars",
                "Explored by NASA Juno and en-route Europa Clipper & ESA JUICE"
            )
        ),
        OrbitalElements(
            id = "saturn", name = "Saturn", subtitle = "Ringed Jewel",
            colorHex = 0xFFEAB308, radiusKm = 58232.0,
            a0 = 9.53667594, aDot = -0.00125060,
            e0 = 0.05386179, eDot = -0.00050991,
            i0 = 2.48599187, iDot = 0.00193609,
            l0 = 49.95424423, lDot = 1222.49362201,
            wBar0 = 92.59887831, wBarDot = -0.41897216,
            omega0 = 113.66242448, omegaDot = -0.28867794,
            absMag = -8.88, isDwarf = false,
            highlights = listOf(
                "Iconic ice-and-rock ring system spans over 280,000 km wide",
                "Moon Titan has thick nitrogen atmosphere and liquid methane lakes",
                "Ring tilt varies dramatically over Saturn's 29.5-year orbit"
            )
        ),
        OrbitalElements(
            id = "uranus", name = "Uranus", subtitle = "Sideways Ice Giant",
            colorHex = 0xFF67E8F9, radiusKm = 25362.0,
            a0 = 19.18916464, aDot = -0.00196176,
            e0 = 0.04725744, eDot = -0.00004397,
            i0 = 0.77263783, iDot = -0.00242939,
            l0 = 313.23810451, lDot = 428.48202785,
            wBar0 = 170.95427630, wBarDot = 0.40805281,
            omega0 = 74.01692503, omegaDot = 0.04240589,
            absMag = -7.19, isDwarf = false,
            highlights = listOf(
                "Rotates nearly on its side with an extreme 97.8° axial tilt",
                "Takes 84 Earth years to complete a single orbit around the Sun",
                "Faint blue-cyan hue caused by methane absorbing red sunlight"
            )
        ),
        OrbitalElements(
            id = "neptune", name = "Neptune", subtitle = "Outer Wind Giant",
            colorHex = 0xFF3B82F6, radiusKm = 24622.0,
            a0 = 30.06992276, aDot = 0.00026291,
            e0 = 0.00859048, eDot = 0.00005105,
            i0 = 1.77004347, iDot = 0.00035372,
            l0 = -55.12002969, lDot = 218.45945325,
            wBar0 = 44.96476227, wBarDot = -0.32241464,
            omega0 = 131.78422574, omegaDot = -0.00508664,
            absMag = -6.87, isDwarf = false,
            highlights = listOf(
                "Farthest major planet — over 4 light-hours from Earth",
                "Supersonic winds exceed 2,000 km/h in its deep atmosphere",
                "Requires binoculars or a telescope to observe (mag ~7.8)"
            )
        ),
        OrbitalElements(
            id = "pluto", name = "Pluto", subtitle = "Kuiper Belt Dwarf Planet",
            colorHex = 0xFFC4B5FD, radiusKm = 1188.3,
            a0 = 39.482, aDot = 0.0,
            e0 = 0.2488, eDot = 0.0,
            i0 = 17.16, iDot = 0.0,
            l0 = 238.929, lDot = 145.178,
            wBar0 = 224.067, wBarDot = 0.0,
            omega0 = 110.299, omegaDot = 0.0,
            absMag = -1.0, isDwarf = true,
            highlights = listOf(
                "Reclassified as a dwarf planet in 2006; heart-shaped nitrogen ice plain",
                "Strongly elliptical, tilted orbit takes 248 Earth years",
                "Visited by NASA New Horizons in July 2015 (requires large telescope)"
            )
        )
    )

    private data class Vec3(val x: Double, val y: Double, val z: Double) {
        operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
        fun length() = sqrt(x * x + y * y + z * z)
    }

    private fun toJulianDate(millis: Long): Double = millis / 86_400_000.0 + 2_440_587.5

    private fun normalizeDeg(angle: Double): Double {
        var a = angle % 360.0
        if (a < 0) a += 360.0
        return a
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI

    private fun heliocentricPosition(el: OrbitalElements, jd: Double): Vec3 {
        val t = (jd - 2451545.0) / 36525.0 // Julian centuries from J2000.0
        val a = el.a0 + el.aDot * t
        val e = el.e0 + el.eDot * t
        val inc = degToRad(el.i0 + el.iDot * t)
        val l = el.l0 + el.lDot * t
        val wBar = el.wBar0 + el.wBarDot * t
        val omega = degToRad(el.omega0 + el.omegaDot * t)
        val w = degToRad(wBar - (el.omega0 + el.omegaDot * t))
        var m = normalizeDeg(l - wBar)
        if (m > 180.0) m -= 360.0
        val mRad = degToRad(m)

        // Solve Kepler's equation E - e*sin(E) = M via Newton-Raphson
        var eccAnomaly = mRad
        repeat(8) {
            eccAnomaly -= (eccAnomaly - e * sin(eccAnomaly) - mRad) / (1.0 - e * cos(eccAnomaly))
        }

        val xPrime = a * (cos(eccAnomaly) - e)
        val yPrime = a * sqrt(1.0 - e * e) * sin(eccAnomaly)

        val cosO = cos(omega)
        val sinO = sin(omega)
        val cosW = cos(w)
        val sinW = sin(w)
        val cosI = cos(inc)
        val sinI = sin(inc)

        val x = (cosW * cosO - sinW * sinO * cosI) * xPrime +
            (-sinW * cosO - cosW * sinO * cosI) * yPrime
        val y = (cosW * sinO + sinW * cosO * cosI) * xPrime +
            (-sinW * sinO + cosW * cosO * cosI) * yPrime
        val z = (sinW * sinI) * xPrime + (cosW * sinI) * yPrime
        return Vec3(x, y, z)
    }

    private fun geocentricEclipticLon(body: OrbitalElements, jd: Double): Double {
        val bp = heliocentricPosition(body, jd)
        val ep = heliocentricPosition(EARTH_ELEMENTS, jd)
        val geo = bp - ep
        return normalizeDeg(radToDeg(atan2(geo.y, geo.x)))
    }

    private fun zodiacConstellation(eclipticLonDeg: Double): String {
        val names = listOf(
            "Pisces", "Aries", "Taurus", "Gemini", "Cancer", "Leo",
            "Virgo", "Libra", "Scorpius", "Sagittarius", "Capricornus", "Aquarius"
        )
        // Approximate J2000 boundary offset (~29° west of tropical sign)
        val shifted = normalizeDeg(eclipticLonDeg - 29.0)
        return names[((shifted / 30.0).toInt()) % 12]
    }

    private fun computeNextEventDate(
        body: OrbitalElements,
        startMillis: Long,
        targetDeltaLonDeg: Double,
        label: String,
        maxDays: Int = 550
    ): String {
        val stepDays = 2
        val startJd = toJulianDate(startMillis)
        var prevDiff = signedDelta(geocentricEclipticLon(body, startJd) -
            normalizeDeg(radToDeg(atan2(-heliocentricPosition(EARTH_ELEMENTS, startJd).y, -heliocentricPosition(EARTH_ELEMENTS, startJd).x))) - targetDeltaLonDeg)
        for (d in stepDays..maxDays step stepDays) {
            val jd = startJd + d
            val ep = heliocentricPosition(EARTH_ELEMENTS, jd)
            val sunLon = normalizeDeg(radToDeg(atan2(-ep.y, -ep.x)))
            val bodyLon = geocentricEclipticLon(body, jd)
            val diff = signedDelta(bodyLon - sunLon - targetDeltaLonDeg)
            if (prevDiff <= 0 && diff >= 0 || prevDiff >= 0 && diff <= 0) {
                if (abs(diff - prevDiff) < 90.0) {
                    val eventMillis = startMillis + d * 86_400_000L
                    return "$label ~${formatShortMonthYear(eventMillis)}"
                }
            }
            prevDiff = diff
        }
        return "$label (beyond 18-mo scan)"
    }

    private fun findRetrogradeWindow(body: OrbitalElements, startMillis: Long): String {
        if (body.id == "earth") return "N/A (Observer reference)"
        val startJd = toJulianDate(startMillis)
        val isNowRetro = isRetrogradeAt(body, startJd)
        if (isNowRetro) {
            for (d in 2..200 step 2) {
                if (!isRetrogradeAt(body, startJd + d)) {
                    return "Active now until ~${formatShortMonthYear(startMillis + d * 86_400_000L)}"
                }
            }
            return "Active now"
        }
        for (d in 2..500 step 3) {
            if (isRetrogradeAt(body, startJd + d)) {
                return "Next begins ~${formatShortMonthYear(startMillis + d * 86_400_000L)}"
            }
        }
        return "None in next 16 months"
    }

    private fun isRetrogradeAt(body: OrbitalElements, jd: Double): Boolean {
        val l1 = geocentricEclipticLon(body, jd - 1.0)
        val l2 = geocentricEclipticLon(body, jd + 1.0)
        return signedDelta(l2 - l1) < 0.0
    }

    private fun signedDelta(angle: Double): Double {
        var d = angle % 360.0
        if (d > 180.0) d -= 360.0
        if (d < -180.0) d += 360.0
        return d
    }

    private fun formatShortMonthYear(millis: Long): String {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = millis }
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        return "${months[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.DAY_OF_MONTH)}, ${cal.get(Calendar.YEAR)}"
    }

    fun computeAllPlanets(
        nowMillis: Long = System.currentTimeMillis(),
        observerCity: String = "New Delhi, IN",
        observerLat: Double = 28.6139
    ): List<PlanetEphemeris> {
        val jd = toJulianDate(nowMillis)
        val obliquity = degToRad(23.439291 - 0.0130042 * ((jd - 2451545.0) / 36525.0))
        val earthPos = heliocentricPosition(EARTH_ELEMENTS, jd)
        val sunVec = Vec3(-earthPos.x, -earthPos.y, -earthPos.z)
        val sunLon = normalizeDeg(radToDeg(atan2(sunVec.y, sunVec.x)))

        return BODIES.map { body ->
            if (body.id == "earth") {
                return@map PlanetEphemeris(
                    id = body.id,
                    name = body.name,
                    subtitle = body.subtitle,
                    colorHex = body.colorHex,
                    radiusKm = body.radiusKm,
                    distanceFromEarthAu = 0.0,
                    distanceFromEarthMillionKm = 0.0,
                    distanceFromSunAu = earthPos.length(),
                    rightAscensionHours = 0.0,
                    declinationDegrees = 0.0,
                    eclipticLongitudeDeg = sunLon,
                    elongationDeg = 0.0,
                    illuminationPercent = 100,
                    apparentMagnitude = -26.74,
                    constellation = "Home World",
                    isRetrograde = false,
                    visibilityStatus = "Observer location: $observerCity (${String.format("%.1f", observerLat)}°)",
                    skyDirection = "Beneath your feet",
                    nextOppositionOrGreatestElong = "Solstices & Equinoxes",
                    nextConjunction = "Perihelion ~Jan 3 yearly",
                    retrogradeWindow = "N/A (Observer reference)",
                    highlights = body.highlights,
                    isDwarfPlanet = false,
                    computedAtMillis = nowMillis
                )
            }

            val bodyPos = heliocentricPosition(body, jd)
            val geo = bodyPos - earthPos
            val distEarthAu = geo.length()
            val distSunAu = bodyPos.length()
            val eclipticLon = normalizeDeg(radToDeg(atan2(geo.y, geo.x)))
            val eclipticLat = radToDeg(asin((geo.z / distEarthAu).coerceIn(-1.0, 1.0)))

            // Convert ecliptic -> equatorial J2000
            val lam = degToRad(eclipticLon)
            val bet = degToRad(eclipticLat)
            val eqX = cos(bet) * cos(lam)
            val eqY = cos(bet) * sin(lam) * cos(obliquity) - sin(bet) * sin(obliquity)
            val eqZ = cos(bet) * sin(lam) * sin(obliquity) + sin(bet) * cos(obliquity)

            val raDeg = normalizeDeg(radToDeg(atan2(eqY, eqX)))
            val raHours = raDeg / 15.0
            val decDeg = radToDeg(asin(eqZ.coerceIn(-1.0, 1.0)))

            // Elongation & Phase angle
            val diffSun = signedDelta(eclipticLon - sunLon)
            val elongation = abs(diffSun)
            val cosPhase = ((distSunAu * distSunAu + distEarthAu * distEarthAu - earthPos.length() * earthPos.length()) /
                (2.0 * distSunAu * distEarthAu)).coerceIn(-1.0, 1.0)
            val phaseAngle = acos(cosPhase)
            val illumination = (((1.0 + cos(phaseAngle)) / 2.0) * 100.0).roundToInt().coerceIn(0, 100)

            // Approximate visual magnitude
            val mag = body.absMag + 5.0 * log10(distSunAu * distEarthAu) + 0.01 * radToDeg(phaseAngle)
            val retro = isRetrogradeAt(body, jd)

            val visibility = when {
                body.id == "pluto" -> "Requires 8\"+ telescope (mag ${String.format("%.1f", mag)})"
                body.id == "neptune" -> if (elongation > 25) "Binoculars/Telescope in night sky" else "Lost in solar glare"
                body.id == "uranus" -> if (elongation > 25) "Binoculars/Dark-sky target" else "Near Sun glare"
                elongation < 15.0 -> "Not visible (too close to Sun glare)"
                diffSun > 0 && elongation in 15.0..60.0 -> "Evening sky (west after sunset)"
                diffSun < 0 && elongation in 15.0..60.0 -> "Morning sky (east before dawn)"
                else -> "Prime night-sky visibility from $observerCity"
            }

            val skyDir = when {
                elongation < 15.0 -> "Behind/near Sun"
                diffSun > 0 && elongation < 90.0 -> "West-Southwest after sunset"
                diffSun < 0 && elongation < 90.0 -> "East-Southeast before dawn"
                else -> "High overnight (transits near midnight)"
            }

            val isInner = body.id == "mercury" || body.id == "venus"
            val nextMajor = if (isInner) {
                computeNextEventDate(body, nowMillis, 22.0, "Greatest elong.", 240)
            } else {
                computeNextEventDate(body, nowMillis, 180.0, "Opposition", 520)
            }
            val nextConj = computeNextEventDate(body, nowMillis, 0.0, "Conjunction", 520)

            PlanetEphemeris(
                id = body.id,
                name = body.name,
                subtitle = body.subtitle,
                colorHex = body.colorHex,
                radiusKm = body.radiusKm,
                distanceFromEarthAu = distEarthAu,
                distanceFromEarthMillionKm = distEarthAu * 149.59787,
                distanceFromSunAu = distSunAu,
                rightAscensionHours = raHours,
                declinationDegrees = decDeg,
                eclipticLongitudeDeg = eclipticLon,
                elongationDeg = elongation,
                illuminationPercent = illumination,
                apparentMagnitude = mag,
                constellation = zodiacConstellation(eclipticLon),
                isRetrograde = retro,
                visibilityStatus = visibility,
                skyDirection = skyDir,
                nextOppositionOrGreatestElong = nextMajor,
                nextConjunction = nextConj,
                retrogradeWindow = findRetrogradeWindow(body, nowMillis),
                highlights = body.highlights,
                isDwarfPlanet = body.isDwarf,
                computedAtMillis = nowMillis
            )
        }
    }

    fun getUpcomingSpaceEvents(nowMillis: Long = System.currentTimeMillis()): List<SpaceEventItem> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)

        fun dateMillis(y: Int, monthZero: Int, day: Int): Long {
            return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(y, monthZero, day, 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val candidates = mutableListOf<SpaceEventItem>()
        for (y in listOf(year, year + 1)) {
            candidates.addAll(
                listOf(
                    SpaceEventItem(
                        id = "quadrantids_$y", title = "Quadrantids Meteor Shower Peak",
                        category = "Meteor Shower", dateLabel = "Jan 3–4, $y",
                        sortTimestampMillis = dateMillis(y, 0, 3),
                        description = "Sharp 6-hour peak capable of 60–120 meteors/hour originating from asteroid 2003 EH1.",
                        visibility = "Best pre-dawn in Northern Hemisphere", badge = DataSourceBadge.PREDICTED
                    ),
                    SpaceEventItem(
                        id = "vernal_$y", title = "March Equinox",
                        category = "Seasonal Alignment", dateLabel = "Mar 20, $y",
                        sortTimestampMillis = dateMillis(y, 2, 20),
                        description = "Sun crosses the celestial equator northward, bringing nearly equal day and night worldwide.",
                        visibility = "Global astronomical milestone", badge = DataSourceBadge.CALCULATED
                    ),
                    SpaceEventItem(
                        id = "lyrids_$y", title = "Lyrids Meteor Shower Peak",
                        category = "Meteor Shower", dateLabel = "Apr 22, $y",
                        sortTimestampMillis = dateMillis(y, 3, 22),
                        description = "Ancient annual shower from comet C/1861 G1 Thatcher producing ~18 fast meteors/hour.",
                        visibility = "Good after midnight under dark skies", badge = DataSourceBadge.PREDICTED
                    ),
                    SpaceEventItem(
                        id = "eta_aquariids_$y", title = "Eta Aquariids Meteor Shower",
                        category = "Meteor Shower", dateLabel = "May 5–6, $y",
                        sortTimestampMillis = dateMillis(y, 4, 6),
                        description = "Debris trail from Halley's Comet known for swift glowing meteors with persistent trains.",
                        visibility = "Best pre-dawn; stronger near tropics & South", badge = DataSourceBadge.PREDICTED
                    ),
                    SpaceEventItem(
                        id = "solstice_jun_$y", title = "June Solstice",
                        category = "Seasonal Alignment", dateLabel = "Jun 21, $y",
                        sortTimestampMillis = dateMillis(y, 5, 21),
                        description = "Sun reaches its northernmost declination — longest day north of the equator.",
                        visibility = "Global astronomical milestone", badge = DataSourceBadge.CALCULATED
                    ),
                    SpaceEventItem(
                        id = "perseids_$y", title = "Perseids Meteor Shower Peak",
                        category = "Meteor Shower", dateLabel = "Aug 12–13, $y",
                        sortTimestampMillis = dateMillis(y, 7, 12),
                        description = "One of the year's brightest showers from comet Swift-Tuttle, up to 60–100 meteors/hour.",
                        visibility = "Excellent from India & Northern Hemisphere", badge = DataSourceBadge.PREDICTED
                    ),
                    SpaceEventItem(
                        id = "equinox_sep_$y", title = "September Equinox",
                        category = "Seasonal Alignment", dateLabel = "Sep 22, $y",
                        sortTimestampMillis = dateMillis(y, 8, 22),
                        description = "Sun crosses the celestial equator southward, signaling autumn north and spring south.",
                        visibility = "Global astronomical milestone", badge = DataSourceBadge.CALCULATED
                    ),
                    SpaceEventItem(
                        id = "orionids_$y", title = "Orionids Meteor Shower Peak",
                        category = "Meteor Shower", dateLabel = "Oct 21, $y",
                        sortTimestampMillis = dateMillis(y, 9, 21),
                        description = "Second annual shower created by Halley's Comet debris, averaging ~20 meteors/hour.",
                        visibility = "Visible globally after midnight", badge = DataSourceBadge.PREDICTED
                    ),
                    SpaceEventItem(
                        id = "leonids_$y", title = "Leonids Meteor Shower Peak",
                        category = "Meteor Shower", dateLabel = "Nov 17, $y",
                        sortTimestampMillis = dateMillis(y, 10, 17),
                        description = "Ultra-fast meteors from comet Tempel-Tuttle hitting Earth's atmosphere at 71 km/s.",
                        visibility = "Best between midnight and dawn", badge = DataSourceBadge.PREDICTED
                    ),
                    SpaceEventItem(
                        id = "geminids_$y", title = "Geminids Meteor Shower Peak",
                        category = "Meteor Shower", dateLabel = "Dec 13–14, $y",
                        sortTimestampMillis = dateMillis(y, 11, 14),
                        description = "King of meteor showers from rocky asteroid 3200 Phaethon — bright multi-colored meteors.",
                        visibility = "Excellent globally; peaks after 10 PM local", badge = DataSourceBadge.PREDICTED
                    ),
                    SpaceEventItem(
                        id = "solstice_dec_$y", title = "December Solstice",
                        category = "Seasonal Alignment", dateLabel = "Dec 21, $y",
                        sortTimestampMillis = dateMillis(y, 11, 21),
                        description = "Sun reaches its southernmost point in the sky — shortest day in Northern Hemisphere.",
                        visibility = "Global astronomical milestone", badge = DataSourceBadge.CALCULATED
                    )
                )
            )
        }

        // Verified NASA eclipse catalog dates (2026–2027)
        candidates.addAll(
            listOf(
                SpaceEventItem(
                    id = "eclipse_solar_aug_2026", title = "Total Solar Eclipse",
                    category = "Eclipse", dateLabel = "Aug 12, 2026",
                    sortTimestampMillis = dateMillis(2026, 7, 12),
                    description = "Path of totality sweeps across Greenland, Iceland, and northern Spain.",
                    visibility = "Partial across parts of Europe & N. America", badge = DataSourceBadge.PREDICTED
                ),
                SpaceEventItem(
                    id = "eclipse_lunar_aug_2026", title = "Partial Lunar Eclipse",
                    category = "Eclipse", dateLabel = "Aug 28, 2026",
                    sortTimestampMillis = dateMillis(2026, 7, 28),
                    description = "Deep partial eclipse with over 93% of the Moon passing through Earth's umbra.",
                    visibility = "Americas, Europe, Africa", badge = DataSourceBadge.PREDICTED
                ),
                SpaceEventItem(
                    id = "eclipse_solar_feb_2027", title = "Annular Solar Eclipse",
                    category = "Eclipse", dateLabel = "Feb 6, 2027",
                    sortTimestampMillis = dateMillis(2027, 1, 6),
                    description = "'Ring of fire' annular eclipse crossing southern South America and West Africa.",
                    visibility = "Chile, Argentina, Atlantic, W. Africa", badge = DataSourceBadge.PREDICTED
                ),
                SpaceEventItem(
                    id = "eclipse_solar_aug_2027", title = "Total Solar Eclipse (Long Totality)",
                    category = "Eclipse", dateLabel = "Aug 2, 2027",
                    sortTimestampMillis = dateMillis(2027, 7, 2),
                    description = "Historic eclipse with up to 6m 22s totality over Egypt, Saudi Arabia, and North Africa.",
                    visibility = "Partial visible across India & Europe", badge = DataSourceBadge.PREDICTED
                )
            )
        )

        val upcomingThreshold = nowMillis - 3 * 86_400_000L
        return candidates
            .filter { it.sortTimestampMillis >= upcomingThreshold }
            .sortedBy { it.sortTimestampMillis }
            .take(12)
    }

    fun formatRightAscension(hours: Double): String {
        val h = hours.toInt()
        val mFull = (hours - h) * 60.0
        val m = mFull.toInt()
        val s = ((mFull - m) * 60.0).toInt()
        return String.format("%02dh %02dm %02ds", h, m, s)
    }

    fun formatDeclination(deg: Double): String {
        val sign = if (deg >= 0) "+" else "-"
        val absDeg = abs(deg)
        val d = absDeg.toInt()
        val m = ((absDeg - d) * 60.0).toInt()
        return String.format("%s%02d° %02d′", sign, d, m)
    }
}
