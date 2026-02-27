/**
 * ProyectoA - Estados en Jetpack Compose con cálculo de importe de beneficio
 * https://proyectoa.com
 */

package proyectoa.com.proyectoaejemploestado

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Context.CLIPBOARD_SERVICE
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
            ) {
                // Variable de estado para controlar qué pantalla mostrar
                var mostrarCalculadora by remember { mutableStateOf(false) }

                if (!mostrarCalculadora) {
                    // Pantalla de Bienvenida
                    PantallaInicio(onEmpezarClick = { mostrarCalculadora = true })
                } else {
                    // Tu pantalla original
                    EstadoLayout()
                }
            }
        }
    }
}

/**
 * Nueva pantalla de entrada que explica la app
 */
@Composable
fun PantallaInicio(onEmpezarClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.moneda),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Calculadora de Beneficio",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Esta aplicación te ayuda a calcular el margen de beneficio exacto " +
                    "aplicando diferentes tipos de redondeo. Introduce el importe base, " +
                    "el porcentaje deseado y obtén el resultado al instante.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onEmpezarClick,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Entrar a la aplicación")
        }
    }
}

// --- A partir de aquí es tu código original intacto ---

@Composable
fun EstadoLayout() {
    var importeEntrada by remember { mutableStateOf("") }
    var porcBeneficioEntrada by remember { mutableStateOf("") }
    var redondeoEntradaAlza by remember { mutableStateOf(false) }
    var redondeoEntradaNormal by remember { mutableStateOf(false) }
    var noRedondeoEntrada by remember { mutableStateOf(true)}

    val importe = importeEntrada.toDoubleOrNull() ?: 0.0
    val porcBeneficio = porcBeneficioEntrada.toDoubleOrNull() ?: 0.0
    val importeBeneficio = calcularBeneficio(importe, porcBeneficio,
        redondeoEntradaAlza, redondeoEntradaNormal)

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = 40.dp)
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(bottom = 1.dp, top = 10.dp)
                .align(alignment = Alignment.CenterHorizontally)
        )
        Text(
            text = stringResource(R.string.texto_informativo),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(bottom = 16.dp, top = 10.dp)
                .align(alignment = Alignment.Start)
        )
        val focusManager = LocalFocusManager.current
        CampoNumero(
            label = R.string.importe_base,
            leadingIcon = R.drawable.moneda,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions (
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            value = importeEntrada,
            onValueChanged = { importeEntrada = it },
            modifier = Modifier
                .padding(bottom = 20.dp)
                .fillMaxWidth(),
        )
        CampoNumero(
            label = R.string.porcentaje_beneficio,
            leadingIcon = R.drawable.porcentaje,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }),
            value = porcBeneficioEntrada,
            onValueChanged = { porcBeneficioEntrada = it },
            modifier = Modifier
                .padding(bottom = 25.dp)
                .fillMaxWidth(),
        )
        CampoNoRedondeo(
            roundUp = noRedondeoEntrada,
            onRoundUpChanged = {
                noRedondeoEntrada = it
                if (noRedondeoEntrada) {
                    redondeoEntradaAlza = false
                    redondeoEntradaNormal = false
                }
                if (!noRedondeoEntrada && !redondeoEntradaAlza && !redondeoEntradaNormal)
                    redondeoEntradaAlza = true
            },
            modifier = Modifier.padding(bottom = 10.dp)
        )
        CampoRedondeoAlza(
            roundUp = redondeoEntradaAlza,
            onRoundUpChanged = {
                redondeoEntradaAlza = it
                if (redondeoEntradaAlza) {
                    redondeoEntradaNormal = false
                    noRedondeoEntrada = false
                }
            },
            modifier = Modifier.padding(bottom = 10.dp)
        )
        CampoRedondeoNormal(
            roundUp = redondeoEntradaNormal,
            onRoundUpChanged = {
                redondeoEntradaNormal = it
                if (redondeoEntradaNormal) {
                    redondeoEntradaAlza = false
                    noRedondeoEntrada = false
                }
            },
            modifier = Modifier.padding(bottom = 20.dp)
        )
        Text(
            text = stringResource(R.string.importe_beneficio, importeBeneficio),
            style = MaterialTheme.typography.titleLarge
        )
        BotonCopiar {
            copiarTextoPortapapeles(importeBeneficio, context)
        }
    }
}

@Composable
fun CampoNumero(
    @StringRes label: Int,
    @DrawableRes leadingIcon: Int,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    value: String,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        singleLine = true,
        leadingIcon = { Icon(painter = painterResource(id = leadingIcon), null) },
        modifier = modifier,
        onValueChange = onValueChanged,
        label = { Text(stringResource(label)) },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions
    )
}

@Composable
fun CampoRedondeoAlza(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.redondear_beneficio_alza))
        Switch(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End),
            checked = roundUp,
            onCheckedChange = onRoundUpChanged
        )
    }
}

@Composable
fun CampoRedondeoNormal(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.redondear_beneficio))
        Switch(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End),
            checked = roundUp,
            onCheckedChange = onRoundUpChanged
        )
    }
}

@Composable
fun CampoNoRedondeo(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.sin_redondeo))
        Switch(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End),
            checked = roundUp,
            onCheckedChange = onRoundUpChanged
        )
    }
}

private fun calcularBeneficio(importe: Double,
                              porcentajeBeneficio: Double = 10.0,
                              redondearAlza: Boolean,
                              redondearNormal: Boolean): String {
    var beneficio = porcentajeBeneficio / 100 * importe
    if (redondearAlza) {
        beneficio = kotlin.math.ceil(beneficio)
    }
    if (redondearNormal) {
        beneficio = kotlin.math.round(beneficio)
    }
    return formatearNumeroSeparadorMiles(beneficio,"€")
}

@Composable
fun BotonCopiar(onClick: () -> Unit) {
    Button(onClick = { onClick() }) {
        Text("Copiar")
    }
}

fun formatearNumeroSeparadorMiles(numero: Double, moneda: String = "€"): String {
    return try {
        val formato = NumberFormat.getNumberInstance(Locale("es", "ES"))
        formato.minimumFractionDigits = 2
        formato.maximumFractionDigits = 2
        formato.format(numero) + moneda
    } catch (e: Exception) {
        "0,00€"
    }
}

fun copiarTextoPortapapeles (texto: String, context: Context) {
    val clipboard = context.getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
    val clipData = ClipData.newPlainText("label", texto)
    clipboard.setPrimaryClip(clipData)
}