package com.example.memoriagua

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private val allImages = listOf(
        "Yvoty" to R.drawable.flor,
        "Karai" to R.drawable.senor,
        "Jagua" to R.drawable.perro,
        "Ysapy" to R.drawable.rocio,
        "Ka’a" to R.drawable.hierba,
        "Ara" to R.drawable.guacamayo,
        "Tatú" to R.drawable.armadillo,
        "Pira" to R.drawable.pez,
        "Mboi" to R.drawable.serpiente,
        "Toro" to R.drawable.toro
    )

    private var cards = mutableListOf<MemoryCard>()
    private var indexSelected: Int? = null
    private lateinit var recyclerCards: RecyclerView
    private lateinit var adapter: CardAdapter
    private lateinit var btnReiniciar: Button
    private lateinit var txtTimer: TextView
    private lateinit var txtTitle: TextView
    private var timer: CountDownTimer? = null
    private var gameOver = false
    private var currentLevel = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerCards = findViewById(R.id.recyclerCards)
        btnReiniciar = findViewById(R.id.btnReiniciar)
        txtTimer = findViewById(R.id.txtTimer)
        txtTitle = findViewById(R.id.txtTitle)

        iniciarNivel(currentLevel)

        btnReiniciar.setOnClickListener {
            currentLevel = 1
            iniciarNivel(currentLevel)
        }
    }

    private fun iniciarNivel(level: Int) {
        gameOver = false
        indexSelected = null
        cards.clear()

        val numImages = when(level) {
            1 -> 2
            2 -> 4
            3 -> 6
            4 -> 8
            else -> 10
        }

        val selected = allImages.shuffled().take(numImages)

        for (img in selected) {
            cards.add(MemoryCard(img.first, img.second))
            cards.add(MemoryCard(img.first, img.second))
        }

        cards.shuffle()

        adapter = CardAdapter(cards) { position ->
            if (!gameOver) flipCard(position)
        }

        recyclerCards.adapter = adapter
        recyclerCards.layoutManager = GridLayoutManager(this, 4)

        txtTitle.text = "Nivel $level"

        iniciarTemporizador()
    }

    private fun flipCard(position: Int) {
        if (cards[position].isFaceUp || cards[position].isMatched) return

        cards[position].isFaceUp = true
        adapter.notifyItemChanged(position)

        if (indexSelected == null) {
            indexSelected = position
        } else {
            val prevIndex = indexSelected!!
            indexSelected = null
            GlobalScope.launch(Dispatchers.Main) {
                delay(700)
                comparar(prevIndex, position)
            }
        }
    }

    private fun comparar(pos1: Int, pos2: Int) {
        val c1 = cards[pos1]
        val c2 = cards[pos2]

        if (c1.text == c2.text) {
            c1.isMatched = true
            c2.isMatched = true
            adapter.notifyItemChanged(pos1)
            adapter.notifyItemChanged(pos2)
            Toast.makeText(this, "✅ Pareja correcta", Toast.LENGTH_SHORT).show()

            if (cards.all { it.isMatched }) {
                timer?.cancel()
                if (currentLevel < 5) {
                    currentLevel++
                    AlertDialog.Builder(this)
                        .setTitle("¡Nivel completado!")
                        .setMessage("Pasando al nivel $currentLevel")
                        .setPositiveButton("Siguiente") { _, _ -> iniciarNivel(currentLevel) }
                        .show()
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("¡Ganaste el juego!")
                        .setMessage("Completaste todos los niveles")
                        .setPositiveButton("Reiniciar") { _, _ ->
                            currentLevel = 1
                            iniciarNivel(currentLevel)
                        }
                        .show()
                }
            }
        } else {
            c1.isFaceUp = false
            c2.isFaceUp = false
            adapter.notifyItemChanged(pos1)
            adapter.notifyItemChanged(pos2)
            Toast.makeText(this, "❌ No coincide", Toast.LENGTH_SHORT).show()
        }
    }

    private fun iniciarTemporizador() {
        timer?.cancel()
        timer = object : CountDownTimer(30000, 1000) { // 30 segundos por nivel
            override fun onTick(millisUntilFinished: Long) {
                txtTimer.text = "Tiempo: ${millisUntilFinished / 1000}s"
            }

            override fun onFinish() {
                gameOver = true
                txtTimer.text = "Tiempo: 0s"
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("¡Perdiste!")
                    .setMessage("Se acabó el tiempo")
                    .setPositiveButton("Reiniciar") { _, _ ->
                        currentLevel = 1
                        iniciarNivel(currentLevel)
                    }
                    .show()
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
