package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.HapticHelper
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun CalculatorCoverScreen(
  onVerifyPin: suspend (String) -> Boolean,
  onUnlockSuccess: () -> Unit,
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var display by remember { mutableStateOf("0") }
  var pendingOperator by remember { mutableStateOf<String?>(null) }
  var firstOperand by remember { mutableStateOf<Double?>(null) }
  var resetNextDigit by remember { mutableStateOf(false) }

  fun inputDigit(d: String) {
    HapticHelper.vibrateTap(context)
    display =
      if (resetNextDigit || display == "0") {
        resetNextDigit = false
        d
      } else {
        (display + d).take(12)
      }
  }

  fun applyOperator(op: String) {
    HapticHelper.vibrateTap(context)
    firstOperand = display.toDoubleOrNull()
    pendingOperator = op
    resetNextDigit = true
  }

  fun evaluateOrUnlock() {
    HapticHelper.vibrateTap(context)
    val candidate = display
    scope.launch {
      if (candidate.length == 4 && candidate.all(Char::isDigit) && onVerifyPin(candidate)) {
        HapticHelper.vibrateSuccess(context)
        onUnlockSuccess()
        return@launch
      }

      val a = firstOperand
      val b = display.toDoubleOrNull()
      val op = pendingOperator
      if (a != null && b != null && op != null) {
        val result =
          when (op) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> if (b != 0.0) a / b else Double.NaN
            else -> b
          }
        display =
          if (result.isNaN() || result.isInfinite()) "Error"
          else if (result % 1.0 == 0.0) result.toLong().toString()
          else "%.4f".format(result).trimEnd('0').trimEnd('.')
        firstOperand = null
        pendingOperator = null
        resetNextDigit = true
      }
    }
  }

  val keyRows =
    listOf(
      listOf("AC", "±", "%", "÷"),
      listOf("7", "8", "9", "×"),
      listOf("4", "5", "6", "-"),
      listOf("1", "2", "3", "+"),
      listOf("0", ".", "="),
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF0A0A0A))
        .systemBarsPadding(),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 440.dp)
          .fillMaxSize()
          .padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.Bottom,
    ) {
      Surface(
        color = Color(0xFF141824),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = strings.calculatorHint,
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF9BA6C1),
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }

      Spacer(modifier = Modifier.weight(1f))

      Text(
        text = display,
        style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
        color = Color.White,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 20.dp).testTag("calc_display"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        keyRows.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            row.forEach { key ->
              val isWide = key == "0"
              val bgColor =
                when (key) {
                  "AC", "±", "%" -> Color(0xFF2B3142)
                  "÷", "×", "-", "+", "=" -> MaterialTheme.colorScheme.primary
                  else -> Color(0xFF181C28)
                }

              Box(
                modifier =
                  Modifier.weight(if (isWide) 2f else 1f)
                    .then(
                      if (isWide) Modifier.height(74.dp) else Modifier.aspectRatio(1f)
                    )
                    .clip(if (isWide) RoundedCornerShape(38.dp) else CircleShape)
                    .background(bgColor)
                    .clickable {
                      when (key) {
                        "AC" -> {
                          display = "0"
                          firstOperand = null
                          pendingOperator = null
                        }
                        "±" -> {
                          display =
                            if (display.startsWith("-")) display.drop(1)
                            else if (display != "0") "-$display" else display
                        }
                        "%" -> {
                          val v = display.toDoubleOrNull() ?: 0.0
                          display = (v / 100.0).toString()
                        }
                        "÷", "×", "-", "+" -> applyOperator(key)
                        "=" -> evaluateOrUnlock()
                        "." -> {
                          if (!display.contains(".")) display += "."
                        }
                        else -> inputDigit(key)
                      }
                    }
                    .testTag("calc_key_$key"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = key,
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White,
                )
              }
            }
          }
        }
      }
    }
  }
}
