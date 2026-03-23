package no.uio.ifi.in2000.team4.weather.data.model
enum class WindDirection {
    N, NE, E, SE, S, SV, V, NV;

    companion object {
        fun fromDegrees(degrees: Double): WindDirection {
            val normalized = ((degrees % 360) + 360) % 360
            val directions = entries
            val index = ((normalized + 22.5) / 45.0).toInt() % directions.size
            return directions[index]
        }
    }
}