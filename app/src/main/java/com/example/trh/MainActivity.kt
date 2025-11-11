package com.example.trh

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale
import kotlin.math.round
import kotlin.math.roundToInt
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TRHScreen() }
    }
}

/** --- UI --- */
@Composable
fun TRHScreen(vm: TrhViewModel = viewModel()) {
    // Constant for display width/height
    val screenWidthRatio = 0.75f

    // States
    val tIn   = vm.tIn.collectAsStateWithLifecycle().value
    val tOut  = vm.tOut.collectAsStateWithLifecycle().value
    val rhIn  = vm.rhIn.collectAsStateWithLifecycle().value
    val rhOut = vm.rhOut.collectAsStateWithLifecycle().value

    // Square side length from screen width
    val cfg = LocalConfiguration.current
    val squareSide: Dp = (cfg.screenWidthDp.dp * screenWidthRatio) // portion of screen width

    // Calculate vapor density (in and out) from Temperature and Relative Humidity
    val vdIn  = vm.vaporDensity(tIn.toDouble(),  rhIn.toDouble())
    val vdOut = vm.vaporDensity(tOut.toDouble(), rhOut.toDouble())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp)
    ) {
// TOP HORIZONTAL SLIDER (RH_in, centered arrangement, screenWidthRatio applied via fraction)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {

            Slider(
                value = rhIn,
                onValueChange = { vm.setRhIn(it) },
                valueRange = 0f..100f,
                steps = 100 - 1,
                modifier = Modifier.fillMaxWidth(screenWidthRatio)

            )
        }

// --- KÖZÉPSŐ BLOKK: KÉT FÜGGŐLEGES SLIDER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(squareSide),            // a sor magassága = cél magasság
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bal: T_in
            Box(
                modifier = Modifier
                    .width(48.dp)               // „vastagság” + fogási zóna
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Slider(
                    value = tIn,
                    onValueChange = { vm.setTIn(it) },
                    valueRange = -10f..30f,
                    steps = ((30f - (-10f)) / 0.1f).toInt() - 1,
                    modifier = Modifier
                        .requiredWidth(squareSide) // !!! ez lesz a látható MAGASSÁG forgatás után
                        .height(40.dp)            // csík vastagsága
                        .graphicsLayer { rotationZ = 270f } // állóvá fordítjuk
                )
            }

            // Jobb: T_out
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Slider(
                    value = tOut,
                    onValueChange = { vm.setTOut(it) },
                    valueRange = -10f..30f,
                    steps = ((30f - (-10f)) / 0.1f).toInt() - 1,
                    modifier = Modifier
                        .requiredWidth(squareSide)
                        .height(40.dp)
                        .graphicsLayer { rotationZ = 270f }
                )
            }
        }


        /*
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(squareSide),                    // a sor vizuális magassága = a "négyzet" oldala
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // BAL: T_in
            Box(
                modifier = Modifier
                    .height(squareSide)                // fix magasság
                    .width(40.dp),                     // "vastagság"
                contentAlignment = Alignment.Center
            ) {
                Slider(
                    value = tIn,
                    onValueChange = { vm.setTIn(it) },
                    valueRange = -10f..30f,
                    steps = 400 - 1,                    // 0.1 °C lépésköz
                    modifier = Modifier
                        .size(width = squareSide, height = 40.dp)
                        //.fillMaxHeight()               // ← EZ A LÉNYEG!
                        //.width(40.dp)                  // (a csík szélessége forgatás előtt)
                        //.height(40.dp)                 // rövid csík a forgatás előtt
                        //.fillMaxWidth()                // ebből lesz a vizuális magasság
                        .graphicsLayer { rotationZ = 270f }
                )
            }

            // JOBB: T_out
            Box(
                modifier = Modifier
                    .height(squareSide)
                    .width(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Slider(
                    value = tOut,
                    onValueChange = { vm.setTOut(it) },
                    valueRange = -10f..30f,
                    steps = 400 - 1,
                    modifier = Modifier
                        .size(width = squareSide, height = 40.dp)
                        //.fillMaxHeight()               // ← EZ A LÉNYEG!
                        //.width(40.dp)                  // (a csík szélessége forgatás előtt)
                        //.height(40.dp)                 // rövid csík a forgatás előtt
                        //.fillMaxWidth()                // ebből lesz a vizuális magasság
                        .graphicsLayer { rotationZ = 270f }
                )
            }
        }

         */
/*
        // MIDDLE BLOCK: vertical sliders
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 96.dp)
            //horizontalArrangement = Arrangement.Absolute.Left
        ) {

            Slider(
                value = tIn,
                onValueChange = { vm.setTIn(it) },
                valueRange = -10f..30f,
                steps = 400 - 1,
                modifier = Modifier
                    .fillMaxWidth(screenWidthRatio)
                    .graphicsLayer { rotationZ = 270f }

            )

            Slider(
                value = tOut,
                onValueChange = { vm.setTOut(it) },
                valueRange = -10f..30f,
                steps = 400 - 1,
                modifier = Modifier
                    .fillMaxWidth(screenWidthRatio)
                    .graphicsLayer { rotationZ = 270f }

            )
        }


*/
/*
        // MIDDLE BLOCK: TWO VERTICAL SLIDERS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(squareSide), // <<< row height equals set portion of screen width
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: T_in (left edge)
            VerticalSlider(
                value = tIn,
                onValueChange = { vm.setTIn(it) },
                valueRange = -10f..30f,
                steps = ((30f - (-10f)) / 0.1f).toInt() - 1,
                modifier = Modifier
                    .height(squareSide) // <<< fixed height
                    .width(40.dp)       // “thickness”
            )

            // Right: T_out (right edge)
            VerticalSlider(
                value = tOut,
                onValueChange = { vm.setTOut(it) },
                valueRange = -10f..30f,
                steps = ((30f - (-10f)) / 0.1f).toInt() - 1,
                modifier = Modifier
                    .height(squareSide) // <<< same fixed height
                    .width(40.dp)
            )
        }

 */

        // BOTTOM HORIZONTAL SLIDER (RH_out, centered arrangement, screenWidthRatio applied via fraction)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Slider(
                value = rhOut,
                onValueChange = { vm.setRhOut(it) },
                valueRange = 0f..100f,
                steps = 100 - 1,
                modifier = Modifier.fillMaxWidth(screenWidthRatio)
            )
        }

        // Display values - right below the horizontal slider
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("  Inside")
                Text("  T_in = ${"%.1f".format(tIn)} °C")
                Text("  RH_in = ${rhIn.roundToInt()} %")                   // ← no decimals
                Text("  VD_in = ${"%.2f".format(vdIn)} g/m³")
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Outside  ")
                Text("T_out = ${"%.1f".format(tOut)} °C  ")
                Text("RH_out = ${rhOut.roundToInt()} %  ")                 // ← no decimals
                Text("VD_out = ${"%.2f".format(vdOut)} g/m³  ")
            }
        }

    }
}

