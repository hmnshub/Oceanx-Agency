package com.oceanx.myorders

import android.os.Bundle
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import androidx.appcompat.app.AppCompatActivity

class SimpleSectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_section)

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Section"
        val tvTitle = findViewById<TextView>(R.id.tvSectionTitle)
        val tvDescription = findViewById<TextView>(R.id.tvSectionDescription)
        val btnBack = findViewById<MaterialButton>(R.id.btnBack)

        tvTitle.text = title
        tvDescription.text = "$title screen is connected. You can now add real APIs and business logic here."

        btnBack.setOnClickListener {
            finish()
        }
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
    }
}
