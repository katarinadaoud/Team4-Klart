package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.query.Query

class AlertsScreenViewModel : ViewModel() {
    private val alertsRepository = AlertsRepository()

    private val capUrls = listOf(
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/d97fa7fa-b93b-4ba8-b0b9-f2bbce896428.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=Yzei6rau5rnRFTW9O9bT8G8GL5s%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/608e2d0f-b311-4f06-ba83-6063a4413014.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=UF6hvbWoVG6%2BpQRYMZhzUwzpTJM%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/71226f90-271e-4a5e-9929-8cf83424f997.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=%2F7w0NYwtriEXrzGj4KYZ6KggFaE%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/473d879e-29b4-41d1-a6b6-c9d86c3c9b7f.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=r4cMwxpp39m%2F3fiKvChbkfl7LEE%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/5de97687-ac9c-406e-98e8-e85938260a85.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=9GdRu8DpItUa4yAu6OGyXnSHE9U%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/dd30c172-9b27-431b-b373-e03142681b7d.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=%2BNDQmsBBSrtC3lSwK1Ob2Xs5%2F1g%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/98e6bf6e-c45b-4469-91b5-71697988b913.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=nyBw1%2BL84ulCIZkcy401FUt%2BPk0%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/0ee44893-2713-462c-9616-9642343b242c.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=cI8LYrdYehOpWKTFYhqCb%2BRH0Vc%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/134d3613-ba31-4585-9ec4-ad368415a1ec.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=IWg%2Fo7uV1%2BxXzRoKf7Iw88jrSjg%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/6ab8ac87-0c2e-4aa0-99f4-d7a0b7319a41.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=VGtpmm3IvKbL%2F93dnYOZ5pvUTMY%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/abc44d26-76ee-435c-8bb3-249f2141ee96.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=nmWYb9uwe1%2F62mDJtx1ivD%2Fovu0%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/cd170868-639e-48ba-b6c4-c4f415f1f96d.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773928258&Signature=WYzShF%2FOKoykoFMWRvrxjyhMANc%3D"
    )

    val data = Query({ capUrls.map { alertsRepository.fromJsonUrl(it) } }, viewModelScope)
}