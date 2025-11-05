package com.example.memoriagua

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CardAdapter(
    private val cards: List<MemoryCard>,
    private val onCardClicked: (Int) -> Unit
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    inner class CardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCard: ImageView = view.findViewById(R.id.imgCard)
        val txtCard: TextView = view.findViewById(R.id.txtCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val card = cards[position]

        if (card.isFaceUp || card.isMatched) {
            holder.imgCard.setImageResource(card.imageRes)
            holder.txtCard.text = card.text
        } else {
            holder.imgCard.setImageResource(0)
            holder.txtCard.text = ""
        }

        holder.itemView.setOnClickListener {
            onCardClicked(position)
        }
    }

    override fun getItemCount() = cards.size
}
