package bo.tuki.app.feature.movements.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiFormHeader
import bo.tuki.app.feature.movements.domain.MovementType
import kotlinx.serialization.Serializable

// Ruta para registrar un movimiento, con el tipo elegido en la hoja del botón `+`.
// Lleva el nombre y no el enum: Navigation lo busca por el nombre de su clase, que
// cambia al minificar, y evitarlo pediría una anotación de Android en `domain`.
@Serializable
data class NewMovementRoute(val typeName: String) {
    constructor(type: MovementType) : this(type.name)

    val type: MovementType get() = MovementType.valueOf(typeName)
}

// Pantalla provisional: solo la cabecera. El formulario llega con TK-76 (gasto) y
// TK-77 (ingreso). Ocupa toda la pantalla, sin barra inferior.
@Composable
fun NewMovementScreen(type: MovementType, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val title = when (type) {
        MovementType.EXPENSE -> R.string.title_new_expense
        MovementType.INCOME -> R.string.title_new_income
    }
    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        TukiFormHeader(title = stringResource(title), onClose = onClose)
    }
}
