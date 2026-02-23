package com.teeratep.myinventory_teeratep

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddEditActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etName: EditText
    private lateinit var etPrice: EditText
    private lateinit var etQuantity: EditText
    private lateinit var btnSave: Button

    private var productId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        dbHelper = DatabaseHelper(this)
        etName = findViewById(R.id.etName)
        etPrice = findViewById(R.id.etPrice)
        etQuantity = findViewById(R.id.etQuantity)
        btnSave = findViewById(R.id.btnSave)

        // รับค่าจาก Intent (กรณีแก้ไข)
        productId = intent.getIntExtra(MainActivity.EXTRA_PRODUCT_ID, -1)
        if (productId != -1) {
            title = "แก้ไขสินค้า"
            etName.setText(intent.getStringExtra(MainActivity.EXTRA_PRODUCT_NAME))
            etPrice.setText(intent.getDoubleExtra(MainActivity.EXTRA_PRODUCT_PRICE, 0.0).toString())
            etQuantity.setText(intent.getIntExtra(MainActivity.EXTRA_PRODUCT_QUANTITY, 0).toString())
        } else {
            title = "เพิ่มสินค้า"
        }

        btnSave.setOnClickListener { saveProduct() }
    }

    private fun saveProduct() {
        val name = etName.text.toString().trim()
        val priceText = etPrice.text.toString().trim()
        val quantityText = etQuantity.text.toString().trim()

        if (name.isEmpty() || priceText.isEmpty() || quantityText.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceText.toDoubleOrNull()
        val quantity = quantityText.toIntOrNull()

        if (price == null || quantity == null) {
            Toast.makeText(this, "ราคาหรือจำนวนไม่ถูกต้อง", Toast.LENGTH_SHORT).show()
            return
        }

        val product = Product(id = productId, name = name, price = price, quantity = quantity)

        if (productId == -1) {
            val result = dbHelper.insertProduct(product)
            if (result > 0) {
                Toast.makeText(this, "เพิ่มสินค้าสำเร็จ", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
        } else {
            val result = dbHelper.updateProduct(product)
            if (result > 0) {
                Toast.makeText(this, "แก้ไขสินค้าสำเร็จ", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
        }
    }
}