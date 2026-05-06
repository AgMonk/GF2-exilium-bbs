package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MenuItem(
    val text: String,
    val leadingIcon: @Composable (() -> Unit)? = null,
    val trailingIcon: @Composable (() -> Unit)? = null,
    val onClick: () -> Unit,
)

@Composable
fun DropdownMenuButton(
    list: List<MenuItem>,
    icon: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, content = icon)
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            list.forEach {
                DropdownMenuItem(
                    text = { Text(it.text, fontSize = 22.sp) },
                    onClick = {
                        it.onClick()
                        expanded = false
                    },
                    leadingIcon = it.leadingIcon,
                    trailingIcon = it.trailingIcon,
                )
            }

        }
    }
}

@Composable
fun DropdownMenuSelector(
    list: List<MenuItem>,
    defaultIndex: Int,
) {
    var text by remember { mutableStateOf(list[defaultIndex].text) }
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp))) {
        Row(
            modifier = Modifier
                .clickable { expanded = true }
                .padding(2.dp)) {
            Text(text = text)
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            list.forEach {
                DropdownMenuItem(
                    text = { Text(it.text, fontSize = 22.sp) },
                    onClick = {
                        it.onClick()
                        text = it.text
                        expanded = false
                    },
                    leadingIcon = it.leadingIcon,
                    trailingIcon = it.trailingIcon,
                )
            }

        }
    }
}