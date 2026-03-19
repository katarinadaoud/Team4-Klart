package no.uio.ifi.in2000.team4.data.alerts.models.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessLevel
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessType

// Definitions are based on the Meteoalarm CAP Profile
// https://gitlab.com/meteoalarm-pm-group/documents/-/raw/master/MeteoAlarm_CAP_Profile_v2.0.pdf?inline=true

@Serializable
data class CapResponseDto(
    val identifier: String,
    val sender: String, // Globally unique identifier for sender
    val sent: String,
    val status: CapStatus,
    val msgType: CapMessageType,
    val scope: CapScope,

    val info: List<CapInfo>
) {
    fun getInfoByLanguage(lang: String): CapInfo? {
        return info.find { it.language.startsWith(lang) }
    }
}

@Serializable
enum class CapStatus {
    @SerialName("Actual")
    ACTUAL,

    @SerialName("Exercise")
    EXERCISE,

    @SerialName("System")
    SYSTEM,

    @SerialName("Test")
    TEST,

    @SerialName("Draft")
    DRAFT,
}

@Serializable
enum class CapMessageType {
    @SerialName("Alert")
    ALERT,

    @SerialName("Update")
    UPDATE,

    @SerialName("Cancel")
    CANCEL,

    @SerialName("Ack")
    ACK,

    @SerialName("Error")
    ERROR,
}

@Serializable
enum class CapScope {
    @SerialName("Public")
    PUBLIC,

    @SerialName("Restricted")
    RESTRICTED,

    @SerialName("Ack")
    ACK,

    @SerialName("Error")
    ERROR,

    @SerialName("Private")
    PRIVATE,
}

@Serializable
data class CapInfo(
    val language: String = "en-US",
    val category: List<CapCategory>,
    val event: String,

    val urgency: CapUrgency,
    val severity: CapSeverity,
    val certainty: CapCertainty,
    val responseType: List<CapResponseType> = emptyList(),

    // https://docs.oasis-open.org/emergency/etl/v1.0/etl-v1.0.html
    val eventCode: List<CapValue> = emptyList(),

    // awareness_level and awareness_type are always present
    val parameter: List<CapValue> = emptyList(),

    val effective: String? = null,
    val onset: String,
    val expires: String,

    val senderName: String,
    val headline: String? = null,
    val description: String? = null,
    val instruction: String? = null,
    val web: String? = null,
    val contact: String? = null,

    val area: List<CapArea> = emptyList()
) {
    fun getParameter(name: String): List<String> {
        return parameter.filter { it.valueName == name }.map { it.value }
    }

    fun getAwarenessLevel(): AwarenessLevel {
        val awarenessParameter = getParameter("awareness_level")
        val code = awarenessParameter.first().split(";").first().toInt();

        return AwarenessLevel.fromCode(code)
    }

    fun getAwarenessType(): AwarenessType {
        val awarenessParameter = getParameter("awareness_type")
        val code = awarenessParameter.first().split(";").first().toInt();

        return AwarenessType.fromCode(code)
    }
}

@Serializable
enum class CapCategory {
    @SerialName("Geo")
    GEOPHYSICAL,

    @SerialName("Met")
    METEOROLOGICAL,

    @SerialName("Safety")
    SAFETY,

    @SerialName("Security")
    SECURITY,

    @SerialName("Rescue")
    RESCUE,

    @SerialName("Fire")
    FIRE,

    @SerialName("Health")
    HEALTH,

    @SerialName("Env")
    ENVIRONMENTAL,

    @SerialName("Transport")
    TRANSPORT,

    @SerialName("Infra")
    INFRASTRUCTURE,

    @SerialName("CBRNE")
    CBRNE,

    @SerialName("Other")
    OTHER,
}

@Serializable
enum class CapUrgency {
    @SerialName("Immediate")
    IMMEDIATE,

    @SerialName("Expected")
    EXPECTED,

    @SerialName("Future")
    FUTURE,

    @SerialName("Past")
    PAST,

    @SerialName("Unknown")
    UNKNOWN,
}

@Serializable
enum class CapSeverity {
    @SerialName("Extreme")
    EXTREME,

    @SerialName("Severe")
    SEVERE,

    @SerialName("Moderate")
    MODERATE,

    @SerialName("Minor")
    Minor,

    @SerialName("Unknown")
    UNKNOWN,
}

@Serializable
enum class CapCertainty {
    @SerialName("Observed")
    OBSERVED,

    @SerialName("Likely")
    LIKELY,

    @SerialName("Possible")
    POSSIBLE,

    @SerialName("Unlikely")
    UNLIKELY,

    @SerialName("Unknown")
    UNKNOWN,
}

@Serializable
enum class CapResponseType {
    @SerialName("Shelter")
    SHELTER,

    @SerialName("Evacuate")
    EVACUATE,

    @SerialName("Prepare")
    PREPARE,

    @SerialName("Execute")
    EXECUTE,

    @SerialName("Avoid")
    AVOID,

    @SerialName("Monitor")
    MONITOR,

    @SerialName("Assess")
    ASSESS,

    @SerialName("AllClear")
    ALL_CLEAR,

    @SerialName("None")
    NONE,
}

@Serializable
data class CapValue(
    val valueName: String,
    val value: String
)

@Serializable
data class CapArea(
    val areaDesc: String,
    val altitude: Double? = null,
    val ceiling: Double? = null,

    val polygon: List<String> = emptyList(),
    val circle: List<String> = emptyList(),
    val geocode: List<CapValue> = emptyList(),
)