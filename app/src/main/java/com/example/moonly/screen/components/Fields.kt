
package com.example.moonly.screen.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.moonly.R
import com.example.moonly.util.millisToDateString
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import androidx.compose.foundation.layout.padding

private val MoonlyPurple = Color(0xFF874879)
private val MoonlyPink = Color(0xFFD9A8C5)
private val MoonlyBorder = Color(0xFFE8DCE6)
private val MoonlyText = Color(0xFF493B47)
private val MoonlyBackground = Color(0xFFFCF7FB)

private val MoonlyShape = RoundedCornerShape(16.dp)

@Composable
fun MoonlyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let {
            { Text(it) }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        enabled = enabled,
        shape = MoonlyShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MoonlyPurple,
            unfocusedBorderColor = MoonlyBorder,
            focusedLabelColor = MoonlyPurple,
            unfocusedLabelColor = MoonlyText.copy(alpha = 0.6f),
            focusedTextColor = MoonlyText,
            unfocusedTextColor = MoonlyText,
            cursorColor = MoonlyPurple,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorBorderColor = Color(0xFFB75B73),
            errorLabelColor = Color(0xFFB75B73)
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true
) {
    var visible by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let {
            { Text(it) }
        },
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),
        trailingIcon = {
            IconButton(
                onClick = {
                    visible = !visible
                }
            ) {
                Icon(
                    painter = painterResource(
                        if (visible) {
                            R.drawable.ic_eye_off
                        } else {
                            R.drawable.ic_eye
                        }
                    ),
                    contentDescription = if (visible) {
                        "Sembunyikan kata sandi"
                    } else {
                        "Tampilkan kata sandi"
                    },
                    tint = MoonlyPurple
                )
            }
        },
        enabled = enabled,
        shape = MoonlyShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MoonlyPurple,
            unfocusedBorderColor = MoonlyBorder,
            focusedLabelColor = MoonlyPurple,
            unfocusedLabelColor = MoonlyText.copy(alpha = 0.6f),
            focusedTextColor = MoonlyText,
            unfocusedTextColor = MoonlyText,
            cursorColor = MoonlyPurple,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorBorderColor = Color(0xFFB75B73)
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    value: String,
    onDateSelected: (String) -> Unit = {},
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    minDate: String? = null,
    maxDate: String? = null
) {
    var showPicker by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = {
                Text(label)
            },
            placeholder = {
                Text("YYYY-MM-DD")
            },
            singleLine = true,
            isError = error != null,
            supportingText = error?.let {
                { Text(it) }
            },
            trailingIcon = {
                Text(
                    text = "▦",
                    color = MoonlyPurple,
                    modifier = Modifier.padding(end = 12.dp)
                )
            },
            shape = MoonlyShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MoonlyPurple,
                unfocusedBorderColor = MoonlyBorder,
                focusedLabelColor = MoonlyPurple,
                unfocusedLabelColor = MoonlyText.copy(alpha = 0.6f),
                focusedTextColor = MoonlyText,
                unfocusedTextColor = MoonlyText,
                cursorColor = MoonlyPurple,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember {
                            MutableInteractionSource()
                        },
                        indication = null
                    ) {
                        showPicker = true
                    }
            )
        }
    }

    if (showPicker) {
        val min = dateToUtcMillis(minDate)
        val max = dateToUtcMillis(maxDate)

        val firstYear = min?.let {
            utcYear(it)
        } ?: 1950

        val lastYear = max?.let {
            utcYear(it)
        } ?: Calendar.getInstance().get(Calendar.YEAR)

        fun isAllowed(millis: Long): Boolean =
            (min == null || millis >= min) &&
                    millis <= (max ?: System.currentTimeMillis())

        val selected = dateToUtcMillis(value)
            ?.takeIf {
                isAllowed(it) && utcYear(it) in firstYear..lastYear
            }

        val state = rememberDatePickerState(
            initialSelectedDateMillis = selected,
            initialDisplayedMonthMillis = selected
                ?: max
                ?: System.currentTimeMillis(),
            yearRange = firstYear..lastYear,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(
                    utcTimeMillis: Long
                ): Boolean {
                    return isAllowed(utcTimeMillis)
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = {
                showPicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onDateSelected(
                                millisToDateString(it)
                            )
                        }
                        showPicker = false
                    }
                ) {
                    Text(
                        "Pilih",
                        color = MoonlyPurple
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPicker = false
                    }
                ) {
                    Text(
                        "Batal",
                        color = MoonlyText
                    )
                }
            },
            shape = RoundedCornerShape(24.dp),
            colors = androidx.compose.material3.DatePickerDefaults.colors(
                containerColor = MoonlyBackground
            )
        ) {
            DatePicker(
                state = state,
                colors = androidx.compose.material3.DatePickerDefaults.colors(
                    selectedDayContainerColor = MoonlyPurple,
                    todayDateBorderColor = MoonlyPink,
                    todayContentColor = MoonlyPurple
                )
            )
        }
    }
}

private fun dateToUtcMillis(date: String?): Long? {
    if (date.isNullOrBlank()) return null

    val format = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    )

    format.timeZone = TimeZone.getTimeZone("UTC")

    return runCatching {
        format.parse(date)?.time
    }.getOrNull()
}

private fun utcYear(millis: Long): Int =
    Calendar.getInstance(
        TimeZone.getTimeZone("UTC")
    ).apply {
        timeInMillis = millis
    }.get(Calendar.YEAR)

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MoonlyPurple,
            contentColor = Color.White,
            disabledContainerColor = MoonlyPink,
            disabledContentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 3.dp,
            pressedElevation = 1.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
        } else {
            Text(
                text = text,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
