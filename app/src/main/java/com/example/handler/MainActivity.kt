package com.example.handler

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    // componentes visuales
    private lateinit var tvFactorial: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvTabla: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var etNumero: EditText

    // Gestion de handler para hilos
    private lateinit var handler: Handler

    // Runnables para ejecutar tareas
    private var factorialRunnable: Runnable? = null
    private var timerRunnable: Runnable? = null
    private var tablaRunnable: Runnable? = null

    // contador de segundos
    private var conteoSegundos = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        tvFactorial = findViewById(R.id.tvFactorial)
        tvTimer = findViewById(R.id.tvTimer)
        tvTabla = findViewById(R.id.tvTabla)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)
        etNumero = findViewById(R.id.etNumero)

        // inicio de handler anexa el hilo principal
        handler = Handler(Looper.getMainLooper())

        // confgiuracion boton inicio
        startButton.setOnClickListener {
            inicioTarea()
        }
        // confgiuracion boton detener
        stopButton.setOnClickListener {
            finTarea()
        }
    }
    private fun inicioTarea(){
        startButton.isEnabled = false
        stopButton.isEnabled = true
        conteoSegundos = 0
        tvFactorial.text = "Calculando Factoral....."
        tvTimer.text = "Tiempo transcurrido: 0s"
        tvTabla.text = ""

        // instanciar el runnable factorial
        factorialRunnable = Runnable {
            calcularFactorial()
        }

        // instanctiar runnable para timer
        timerRunnable = object : Runnable{
            override fun run() {
                conteoSegundos++
                tvTimer.text = "Tiempo transcurrido: ${conteoSegundos}s"

                if (conteoSegundos == 5){
                    inicioMultiplicacion()
                }
                // iniciamos el siguiente conteo despues de 1 segungo
                handler.postDelayed(this, 1000)
            }
        }
        // programar ejecucipon de factorial con 2 segundo de retraso
        handler.postDelayed(factorialRunnable!!,2000)
        // programar el inicio del contador
        handler.post(timerRunnable!!)
    }
    private fun finTarea(){
        startButton.isEnabled = true
        stopButton.isEnabled = false
        // eliminar todos los runnables
        handler.removeCallbacksAndMessages(null)

        tvFactorial.text = "tarea cancelada"
        tvTimer.text = ""
        tvTabla.text = ""
    }
    private fun calcularFactorial(){
        val numero = 30L
        var result = 1L
        for(i in 1..numero){
            result*=i
        }
        tvFactorial.text = "Factorial de $numero es igual a: $result"
    }
    private fun inicioMultiplicacion(){
        val numero = etNumero.text.toString().toIntOrNull() ?: 1

        // ejecutar la tarea runnable
        tablaRunnable = Runnable {
            // creamos Thread para motrar resultados de la tabla
            Thread{
                val tableBuilder = StringBuilder()
                for(i in 1..20) {
                    val result = numero * 1
                    val linea = "$numero x $i = $result"
                    tableBuilder.append(linea)
                    handler.post{
                        tvTabla.text = tableBuilder.toString()
                    }
                    try {
                        Thread.sleep(500)
                    }
                    catch (e: InterruptedException){
                        Thread.currentThread().interrupt()
                    }
                }
            }.start()
        }
        handler.post(tablaRunnable!!)
    }
}