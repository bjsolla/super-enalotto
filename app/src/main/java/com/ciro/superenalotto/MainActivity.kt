package com.ciro.superenalotto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ciro.superenalotto.ui.screens.SchermataPrincipale
import com.ciro.superenalotto.ui.theme.SuperEnalottoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SuperEnalottoTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column {
                        SchermataPrincipale()
                        DisclaimerGiocoResponsabile()
                    }
                }
            }
        }
    }
}

@Composable
private fun DisclaimerGiocoResponsabile() {
    Text(
        text = "Le estrazioni del SuperEnalotto sono eventi indipendenti: le statistiche storiche " +
            "non garantiscono alcuna vincita e non modificano la probabilità delle estrazioni future. " +
            "Gioca responsabilmente: non è consentito ai minori di 18 anni.",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(16.dp)
    )
}
