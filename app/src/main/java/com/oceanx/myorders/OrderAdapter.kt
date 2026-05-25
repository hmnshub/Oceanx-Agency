package com.oceanx.myorders

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class OrderAdapter(
    private var orders: List<Order>,
    private val onInvoiceClick: (Order) -> Unit,
    private val onBookAgainClick: (Order) -> Unit,
    private val onMoreClick: (Order, String) -> Unit,
    private val onCardClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderTitle: TextView = view.findViewById(R.id.tvOrderTitle)
        val tvOrderMeta: TextView = view.findViewById(R.id.tvOrderMeta)
        val tvOrderPrice: TextView = view.findViewById(R.id.tvOrderPrice)
        val tvPickup: TextView = view.findViewById(R.id.tvPickup)
        val tvDrop: TextView = view.findViewById(R.id.tvDrop)
        val tvStatusChip: TextView = view.findViewById(R.id.tvStatusChip)
        val btnInvoice: MaterialButton = view.findViewById(R.id.btnInvoice)
        val btnBookAgain: MaterialButton = view.findViewById(R.id.btnBookAgain)
        val ivMenu: ImageView = view.findViewById(R.id.ivMenu)
        val ivVehicle: ImageView = view.findViewById(R.id.ivVehicle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderTitle.text = order.title
        holder.tvOrderMeta.text = "${order.dateTime}  |  Order ID: #${order.id}"
        holder.tvOrderPrice.text = order.price
        holder.tvPickup.text = "Pickup: ${order.pickupAddress}"
        holder.tvDrop.text = "Drop: ${order.dropAddress}"
        holder.tvStatusChip.text = order.status.uppercase()

        val (statusColor, statusBg) = when (order.status) {
            "Cancelled" -> Pair("#BB3A3A", R.drawable.bg_status_cancelled)
            "Completed" -> Pair("#1B8B46", R.drawable.bg_status_completed)
            else -> Pair("#6A5F00", R.drawable.bg_status_default)
        }
        holder.tvStatusChip.setTextColor(Color.parseColor(statusColor))
        holder.tvStatusChip.setBackgroundResource(statusBg)

        holder.btnInvoice.setOnClickListener { onInvoiceClick(order) }
        holder.btnBookAgain.setOnClickListener { onBookAgainClick(order) }
        holder.itemView.setOnClickListener { onCardClick(order) }

        holder.ivMenu.setOnClickListener { menuAnchor ->
            val popupMenu = PopupMenu(menuAnchor.context, menuAnchor)
            popupMenu.menu.add("View details")
            popupMenu.menu.add("Share order")
            popupMenu.menu.add("Help")
            popupMenu.setOnMenuItemClickListener { item ->
                onMoreClick(order, item.title.toString())
                true
            }
            popupMenu.show()
        }
    }

    override fun getItemCount() = orders.size

    fun updateOrders(newOrders: List<Order>) {
        this.orders = newOrders
        notifyDataSetChanged()
    }
}
