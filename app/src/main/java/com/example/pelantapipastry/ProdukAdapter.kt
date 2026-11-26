
package com.example.pelantapipastry

import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class ProdukAdapter(
    private var daftarProduk: ArrayList<Produk>,
    private val onClick: (Produk) -> Unit,
    private val onLongClick: (Produk) -> Unit
) : RecyclerView.Adapter<ProdukAdapter.ProdukViewHolder>() {

    class ProdukViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val ivFotoProdukItem: ImageView =
            itemView.findViewById(R.id.ivFotoProdukItem)

        val tvNamaProduk: TextView =
            itemView.findViewById(R.id.tvNamaProduk)

        val tvKategori: TextView =
            itemView.findViewById(R.id.tvKategori)

        val tvHarga: TextView =
            itemView.findViewById(R.id.tvHarga)

        val tvStok: TextView =
            itemView.findViewById(R.id.tvStok)

        val tvKadaluarsa: TextView =
            itemView.findViewById(R.id.tvKadaluarsa)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProdukViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produk, parent, false)

        return ProdukViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProdukViewHolder,
        position: Int
    ) {
        val produk = daftarProduk[position]
        val context = holder.itemView.context

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        holder.tvNamaProduk.text = produk.namaProduk

        holder.tvKategori.text = context.getString(
            R.string.format_kategori_produk,
            produk.kategori
        )

        holder.tvHarga.text = context.getString(
            R.string.format_harga_produk,
            formatRupiah.format(produk.harga)
        )

        holder.tvStok.text = context.getString(
            R.string.format_stok_produk,
            produk.stok
        )

        holder.tvKadaluarsa.text = context.getString(
            R.string.format_kadaluarsa_produk,
            produk.tanggalKadaluarsa
        )

        // Menampilkan foto produk
        val fotoPath = produk.fotoPath

        Glide.with(holder.ivFotoProdukItem)
            .clear(holder.ivFotoProdukItem)

        holder.ivFotoProdukItem.setImageResource(
            R.drawable.img_croissant
        )

        if (!fotoPath.isNullOrEmpty()) {
            try {
                when {
                    // Foto berupa Base64 dari Firestore
                    fotoPath.startsWith("data:image/") -> {
                        val bagianBase64 = fotoPath.substringAfter(",")

                        val fotoBytes = Base64.decode(
                            bagianBase64,
                            Base64.DEFAULT
                        )

                        Glide.with(holder.ivFotoProdukItem)
                            .load(fotoBytes)
                            .placeholder(R.drawable.img_croissant)
                            .error(R.drawable.img_croissant)
                            .into(holder.ivFotoProdukItem)
                    }

                    // Foto berupa URL online
                    fotoPath.startsWith("https://") -> {
                        Glide.with(holder.ivFotoProdukItem)
                            .load(fotoPath)
                            .placeholder(R.drawable.img_croissant)
                            .error(R.drawable.img_croissant)
                            .into(holder.ivFotoProdukItem)
                    }

                    // Foto berupa file lokal
                    else -> {
                        val fileFoto = File(fotoPath)

                        if (fileFoto.exists()) {
                            Glide.with(holder.ivFotoProdukItem)
                                .load(fileFoto)
                                .placeholder(R.drawable.img_croissant)
                                .error(R.drawable.img_croissant)
                                .into(holder.ivFotoProdukItem)
                        }
                    }
                }
            } catch (e: Exception) {
                holder.ivFotoProdukItem.setImageResource(
                    R.drawable.img_croissant
                )
            }
        }

        holder.itemView.setOnClickListener {
            onClick(produk)
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(produk)
            true
        }
    }

    override fun getItemCount(): Int {
        return daftarProduk.size
    }

    fun updateData(dataBaru: ArrayList<Produk>) {
        daftarProduk = dataBaru
        notifyDataSetChanged()
    }
}
