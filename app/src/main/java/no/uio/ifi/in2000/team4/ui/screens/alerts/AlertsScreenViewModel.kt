package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.query.Query

class AlertsScreenViewModel : ViewModel() {
    private val alertsRepository = AlertsRepository()

    private val capUrls = listOf(
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/d97fa7fa-b93b-4ba8-b0b9-f2bbce896428.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=EX3tSdgXBy1I6eIqnVEbaZle1Tc%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/608e2d0f-b311-4f06-ba83-6063a4413014.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=0cNXTLWS%2FC7XnpNZ2rOCcrq%2BZtA%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/71226f90-271e-4a5e-9929-8cf83424f997.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=ksVaTfHXtWltH77qOWmW%2BrRfRIU%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/473d879e-29b4-41d1-a6b6-c9d86c3c9b7f.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=CP4r9ebalilOF3Yay%2FHrVa2C6dk%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/5de97687-ac9c-406e-98e8-e85938260a85.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=p%2BNWFE7HR%2FYiAnOw3nZiTTpE5R8%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/dd30c172-9b27-431b-b373-e03142681b7d.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=UKRgvaH%2FiZLTqlMdPeeX9XtADUk%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/98e6bf6e-c45b-4469-91b5-71697988b913.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=Ru9g0KWPSduGZYuUItTZHxVvEpg%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/0ee44893-2713-462c-9616-9642343b242c.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=S9kYdd26RwfJt0fIAt8MZlxiEow%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/134d3613-ba31-4585-9ec4-ad368415a1ec.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=RITEc8P3UFEtPG2K690CzxhjCNM%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/6ab8ac87-0c2e-4aa0-99f4-d7a0b7319a41.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=e773eL4m5ucWdEJoSHkNzLDsbqM%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/abc44d26-76ee-435c-8bb3-249f2141ee96.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=8ALKh5Sk5rj5t7yZiRGvuZZ7v3g%3D",
        "https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/cd170868-639e-48ba-b6c4-c4f415f1f96d.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773952184&Signature=95JZ1eyCTZzzZ%2BnhIZwDTl2U6Qc%3D",
    )

    val data = Query({ capUrls.map { alertsRepository.fromJsonUrl(it) } }, viewModelScope)
}