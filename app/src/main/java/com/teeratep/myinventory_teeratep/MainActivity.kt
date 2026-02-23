package com.teeratep.myinventory_teeratep

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

import android.app.AlertDialog
import android.content.Intent
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ProductAdapter
    private lateinit var recyclerView: RecyclerView
    private val productList = mutableListOf<Product>()

    companion object {
        const val REQUEST_ADD = 1
        const val REQUEST_EDIT = 2
        const val EXTRA_PRODUCT_ID = "product_id"
        const val EXTRA_PRODUCT_NAME = "product_name"
        const val EXTRA_PRODUCT_PRICE = "product_price"
        const val EXTRA_PRODUCT_QUANTITY = "product_quantity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerView)

        // ✅ แก้จาก FloatingActionButton → ExtendedFloatingActionButton
        val fab: ExtendedFloatingActionButton = findViewById(R.id.fabAdd)

        adapter = ProductAdapter(
            productList,
            onEditClick = { product -> openEditActivity(product) },
            onDeleteClick = { product, position -> confirmDelete(product, position) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fab.setOnClickListener {
            startActivityForResult(
                Intent(this, AddEditActivity::class.java), REQUEST_ADD
            )
        }

        loadProducts()
    }

    private fun loadProducts() {
        productList.clear()
        productList.addAll(dbHelper.getAllProducts())
        adapter.notifyDataSetChanged()
    }

    private fun openEditActivity(product: Product) {
        val intent = Intent(this, AddEditActivity::class.java).apply {
            putExtra(EXTRA_PRODUCT_ID, product.id)
            putExtra(EXTRA_PRODUCT_NAME, product.name)
            putExtra(EXTRA_PRODUCT_PRICE, product.price)
            putExtra(EXTRA_PRODUCT_QUANTITY, product.quantity)
        }
        startActivityForResult(intent, REQUEST_EDIT)
    }

    private fun confirmDelete(product: Product, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("ลบสินค้า")
            .setMessage("ต้องการลบ \"${product.name}\" ใช่หรือไม่?")
            .setPositiveButton("ลบ") { _, _ ->
                dbHelper.deleteProduct(product.id)
                adapter.removeAt(position)
                Toast.makeText(this, "ลบสินค้าแล้ว", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            loadProducts()
        }
    }
}