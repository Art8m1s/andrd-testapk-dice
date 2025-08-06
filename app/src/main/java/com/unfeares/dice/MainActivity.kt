package com.unfeares.dice

import android.media.SoundPool
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible

class MainActivity : AppCompatActivity() {

    private lateinit var diceImages: List<ImageView>
    private lateinit var checkBoxes: List<CheckBox>
    private var fixedDice = BooleanArray(6) { false }
    private lateinit var soundPool: SoundPool
    private var diceSoundId: Int = 0
    private var visibleDiceCount = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        initSound()
        setupDiceCountSelector()
        updateDiceVisibility()
    }

    private fun initViews() {
        diceImages = listOf(
            findViewById(R.id.dice1),
            findViewById(R.id.dice2),
            findViewById(R.id.dice3),
            findViewById(R.id.dice4),
            findViewById(R.id.dice5),
            findViewById(R.id.dice6)
        )

        checkBoxes = listOf(
            findViewById(R.id.checkBox1),
            findViewById(R.id.checkBox2),
            findViewById(R.id.checkBox3),
            findViewById(R.id.checkBox4),
            findViewById(R.id.checkBox5),
            findViewById(R.id.checkBox6)
        )

        // Начальные изображения кубиков
        diceImages.forEach { it.setImageResource(R.drawable.dice_1) }

        findViewById<Button>(R.id.rollButton).setOnClickListener {
            rollDice()
        }

        checkBoxes.forEachIndexed { index, checkBox ->
            checkBox.setOnCheckedChangeListener { _, isChecked ->
                fixedDice[index] = isChecked
            }
        }
    }

    private fun initSound() {
        soundPool = SoundPool.Builder().setMaxStreams(1).build()
        diceSoundId = soundPool.load(this, R.raw.dice_roll, 1)
    }

    private fun setupDiceCountSelector() {
        val diceCountSpinner = findViewById<Spinner>(R.id.diceCountSpinner)
        ArrayAdapter.createFromResource(
            this,
            R.array.dice_count_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            diceCountSpinner.adapter = adapter
        }

        diceCountSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                visibleDiceCount = position + 1
                updateDiceVisibility()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun updateDiceVisibility() {
        diceImages.forEachIndexed { index, imageView ->
            val shouldBeVisible = index < visibleDiceCount
            imageView.isVisible = shouldBeVisible
            checkBoxes[index].isVisible = shouldBeVisible

            if (!shouldBeVisible) {
                fixedDice[index] = false
                checkBoxes[index].isChecked = false
            }
        }
    }

    private fun rollDice() {
        soundPool.play(diceSoundId, 1.0f, 1.0f, 0, 0, 1.0f)

        for (i in 0 until visibleDiceCount) {
            if (!fixedDice[i]) {
                val randomValue = (1..6).random()
                updateDiceImage(i, randomValue)
            }
        }
    }

    private fun updateDiceImage(index: Int, value: Int) {
        val drawableId = when (value) {
            1 -> R.drawable.dice_1
            2 -> R.drawable.dice_2
            3 -> R.drawable.dice_3
            4 -> R.drawable.dice_4
            5 -> R.drawable.dice_5
            else -> R.drawable.dice_6
        }
        diceImages[index].setImageResource(drawableId)
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }
}