package com.oceanx.myorders

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.tabs.TabLayout

class MyOrdersActivity : AppCompatActivity() {

    private enum class SortType { NONE, PRICE_LOW_HIGH, PRICE_HIGH_LOW, ORDER_ID }

    private lateinit var rvOrders: RecyclerView
    private lateinit var orderAdapter: OrderAdapter
    private var allOrders = mutableListOf<Order>()
    private var selectedTab = "All"
    private var currentQuery = ""
    private var selectedSort = SortType.NONE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_orders)

        setupTopActions()
        rvOrders = findViewById(R.id.rvOrders)
        rvOrders.layoutManager = LinearLayoutManager(this)

        orderAdapter = OrderAdapter(
            orders = emptyList(),
            onInvoiceClick = { order ->
                Toast.makeText(this, "Invoice downloaded for #${order.id}", Toast.LENGTH_SHORT).show()
            },
            onBookAgainClick = { order ->
                val newOrder = order.copy(
                    id = "ORD" + (System.currentTimeMillis() % 100000),
                    dateTime = "Just now",
                    isBookedAgain = true,
                    status = "Completed"
                )
                allOrders.add(0, newOrder)
                applyCurrentFilters()
                Toast.makeText(this, "Booked again: ${newOrder.id}", Toast.LENGTH_SHORT).show()
            },
            onMoreClick = { order, action ->
                Toast.makeText(this, "$action: #${order.id}", Toast.LENGTH_SHORT).show()
            },
            onCardClick = { order ->
                Toast.makeText(this, "Opening order #${order.id}", Toast.LENGTH_SHORT).show()
            }
        )
        rvOrders.adapter = orderAdapter

        setupBottomNavigation()
        setupTabs()
        loadMockData()
    }

    private fun setupTopActions() {
        val searchView = findViewById<SearchView>(R.id.searchView)
        val btnFilter = findViewById<MaterialButton>(R.id.btnFilter)
        val btnSort = findViewById<MaterialButton>(R.id.btnSort)
        val closeInfo = findViewById<View>(R.id.ivInfoClose)
        val infoBanner = findViewById<View>(R.id.infoBanner)

        btnFilter.setOnClickListener {
            showFilterMenu(btnFilter)
        }

        btnSort.setOnClickListener {
            showSortMenu(btnSort)
        }

        closeInfo.setOnClickListener {
            infoBanner.visibility = View.GONE
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentQuery = query.orEmpty()
                applyCurrentFilters()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                applyCurrentFilters()
                return true
            }
        })
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_orders

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    openSection("Home")
                    true
                }

                R.id.nav_orders -> {
                    Toast.makeText(this, "Orders", Toast.LENGTH_SHORT).show()
                    true
                }

                R.id.nav_payments -> {
                    openSection("Payments")
                    true
                }

                R.id.nav_account -> {
                    openSection("Account")
                    true
                }

                else -> false
            }
        }

        bottomNav.setOnItemReselectedListener { item ->
            if (item.itemId == R.id.nav_orders) {
                rvOrders.smoothScrollToPosition(0)
            }
        }
    }

    private fun setupTabs() {
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        styleSelectedTab(tabLayout, 0)

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                styleSelectedTab(tabLayout, tab?.position ?: 0)
                when (tab?.position) {
                    0 -> selectedTab = "All"
                    1 -> selectedTab = "Completed"
                    2 -> selectedTab = "Cancelled"
                    3 -> selectedTab = "BookedAgain"
                }
                applyCurrentFilters()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                tab?.view?.setBackgroundResource(R.drawable.tab_unselected_background)
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadMockData() {
        allOrders = mutableListOf(
            Order(
                id = "ORD12345",
                title = "Four Wheeler",
                dateTime = "05 Feb, 4:46 PM",
                price = "Rs 229.0",
                pickupAddress = "741, Gumanwara",
                dropAddress = "00, Main Rd, Shivaji Nagar, Jhansi",
                status = "Cancelled",
                isBookedAgain = true
            ),
            Order(
                id = "ORD12346",
                title = "Four Wheeler",
                dateTime = "05 Feb, 4:46 PM",
                price = "Rs 229.0",
                pickupAddress = "741, Gumanwara",
                dropAddress = "00, Main Rd, Shivaji Nagar, Jhansi",
                status = "Cancelled",
                isBookedAgain = false
            ),
            Order(
                id = "ORD12347",
                title = "Four Wheeler",
                dateTime = "05 Feb, 4:46 PM",
                price = "Rs 1515.0",
                pickupAddress = "332, Gumanwara",
                dropAddress = "GC72+GGV, Kamrari, Madhya Pradesh",
                status = "Cancelled",
                isBookedAgain = true
            ),
            Order(
                id = "ORD12348",
                title = "Four Wheeler",
                dateTime = "05 Feb, 4:46 PM",
                price = "Rs 1634.0",
                pickupAddress = "332, Gumanwara",
                dropAddress = "GC72+GGV, Kamrari, Madhya Pradesh",
                status = "Completed",
                isBookedAgain = false
            ),
            Order(
                id = "ORD12349",
                title = "Two Wheeler",
                dateTime = "02 Feb, 1:15 PM",
                price = "Rs 120.0",
                pickupAddress = "Block C, Gandhi Nagar",
                dropAddress = "City Center, Jhansi",
                status = "Completed",
                isBookedAgain = false
            ),
            Order(
                id = "ORD12350",
                title = "Four Wheeler",
                dateTime = "31 Jan, 9:30 AM",
                price = "Rs 850.0",
                pickupAddress = "Medical College Rd",
                dropAddress = "Railway Station, Jhansi",
                status = "Completed",
                isBookedAgain = true
            ),
            Order(
                id = "ORD12351",
                title = "Three Wheeler",
                dateTime = "28 Jan, 11:20 AM",
                price = "Rs 150.0",
                pickupAddress = "Sadar Bazaar",
                dropAddress = "Elite Crossing, Jhansi",
                status = "Cancelled",
                isBookedAgain = false
            )
        )
        applyCurrentFilters()
    }

    private fun applyCurrentFilters() {
        val tabFiltered = when (selectedTab) {
            "All" -> allOrders
            "Completed" -> allOrders.filter { it.status == "Completed" }
            "Cancelled" -> allOrders.filter { it.status == "Cancelled" }
            "BookedAgain" -> allOrders.filter { it.isBookedAgain }
            else -> allOrders
        }

        val queryFiltered = if (currentQuery.isBlank()) {
            tabFiltered
        } else {
            tabFiltered.filter {
                it.id.contains(currentQuery, ignoreCase = true) ||
                    it.pickupAddress.contains(currentQuery, ignoreCase = true) ||
                    it.dropAddress.contains(currentQuery, ignoreCase = true)
            }
        }

        val sorted = when (selectedSort) {
            SortType.PRICE_LOW_HIGH -> queryFiltered.sortedBy { extractPrice(it.price) }
            SortType.PRICE_HIGH_LOW -> queryFiltered.sortedByDescending { extractPrice(it.price) }
            SortType.ORDER_ID -> queryFiltered.sortedBy { it.id }
            SortType.NONE -> queryFiltered
        }

        orderAdapter.updateOrders(sorted)
    }

    private fun styleSelectedTab(tabLayout: TabLayout, position: Int) {
        for (index in 0 until tabLayout.tabCount) {
            val tab = tabLayout.getTabAt(index)
            if (index == position) {
                tab?.view?.setBackgroundResource(R.drawable.tab_selected_background)
            } else {
                tab?.view?.setBackgroundResource(R.drawable.tab_unselected_background)
            }
        }
    }

    private fun showFilterMenu(anchor: View) {
        val popupMenu = PopupMenu(this, anchor)
        popupMenu.menu.add("All Orders")
        popupMenu.menu.add("Completed")
        popupMenu.menu.add("Cancelled")
        popupMenu.menu.add("Booked Again")

        popupMenu.setOnMenuItemClickListener { item ->
            val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
            when (item.title.toString()) {
                "All Orders" -> tabLayout.getTabAt(0)?.select()
                "Completed" -> tabLayout.getTabAt(1)?.select()
                "Cancelled" -> tabLayout.getTabAt(2)?.select()
                "Booked Again" -> tabLayout.getTabAt(3)?.select()
            }
            true
        }
        popupMenu.show()
    }

    private fun showSortMenu(anchor: View) {
        val popupMenu = PopupMenu(this, anchor)
        popupMenu.menu.add("Price: Low to High")
        popupMenu.menu.add("Price: High to Low")
        popupMenu.menu.add("Order ID")
        popupMenu.menu.add("Clear Sort")

        popupMenu.setOnMenuItemClickListener { item ->
            selectedSort = when (item.title.toString()) {
                "Price: Low to High" -> SortType.PRICE_LOW_HIGH
                "Price: High to Low" -> SortType.PRICE_HIGH_LOW
                "Order ID" -> SortType.ORDER_ID
                else -> SortType.NONE
            }
            applyCurrentFilters()
            true
        }
        popupMenu.show()
    }

    private fun extractPrice(priceText: String): Double {
        return priceText.replace("Rs", "")
            .replace(",", "")
            .trim()
            .toDoubleOrNull()
            ?: 0.0
    }

    private fun openSection(title: String) {
        val intent = Intent(this, SimpleSectionActivity::class.java)
        intent.putExtra(SimpleSectionActivity.EXTRA_TITLE, title)
        startActivity(intent)
    }
}
