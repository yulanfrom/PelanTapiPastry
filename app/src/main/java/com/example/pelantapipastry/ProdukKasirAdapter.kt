
package com.example.pelantapipastry

import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class ProdukKasirAdapter(
    private var daftarProduk: ArrayList<Produk>,
    private val onTambah: (Produk) -> Unit
) : RecyclerView.Adapter<ProdukKasirAdapter.ProdukKasirViewHolder>() {

    class ProdukKasirViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val ivFoto: ImageView =
            itemView.findViewById(R.id.ivFotoProdukKasir)

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNamaProdukKasir)

        val tvKategori: TextView =
            itemView.findViewById(R.id.tvKategoriKasir)

        val tvHarga: TextView =
            itemView.findViewById(R.id.tvHargaKasir)

        val tvStok: TextView =
            itemView.findViewById(R.id.tvStokKasir)

        val btnTambah: MaterialButton =
            itemView.findViewById(R.id.btnTambahKeKeranjang)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProdukKasirViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produk_kasir, parent, false)

        return ProdukKasirViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProdukKasirViewHolder,
        position: Int
    ) {
        val produk = daftarProduk[position]
        val context = holder.itemView.context

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        // MENAMPILKAN FOTO PRODUK
        val fotoPath = produk.fotoPath

        Glide.with(holder.ivFoto)
            .clear(holder.ivFoto)

        holder.ivFoto.setImageResource(
            R.drawable.img_croissant
        )

        if (!fotoPath.isNullOrEmpty()) {
            try {
                when {
                    // FOTO BASE64 DARI FIRESTORE
                    fotoPath.startsWith("data:image/") -> {
                        val base64 = fotoPath.substringAfter(",")

                        val bytes = Base64.decode(
                            base64,
                            Base64.DEFAULT
                        )

                        Glide.with(holder.ivFoto)
                            .load(bytes)
                            .placeholder(R.drawable.img_croissant)
                            .error(R.drawable.img_croissant)
                            .into(holder.ivFoto)
                    }

                    // FOTO DARI URL ONLINE
                    fotoPath.startsWith("https://") -> {
                        Glide.with(holder.ivFoto)
                            .load(fotoPath)
                            .placeholder(R.drawable.img_croissant)
                            .error(R.drawable.img_croissant)
                            .into(holder.ivFoto)
                    }

                    // FOTO DARI PENYIMPANAN LOKAL
                    else -> {
                        val fileFoto = File(fotoPath)

                        if (fileFoto.exists()) {
                            Glide.with(holder.ivFoto)
                                .load(fileFoto)
                                .placeholder(R.drawable.img_croissant)
                                .error(R.drawable.img_croissant)
                                .into(holder.ivFoto)
                        }
                    }
                }
            } catch (e: Exception) {
                holder.ivFoto.setImageResource(
                    R.drawable.img_croissant
                )
            }
        }

        // INFORMASI PRODUK
        holder.tvNama.text = produk.namaProduk

        holder.tvKategori.text = context.getString(
            R.string.format_kategori_produk,
            produk.kategori
        )

        holder.tvHarga.text = context.getString(
            R.string.format_harga_produk,
            formatRupiah.format(produk.harga)
        )

        holder.tvStok.text = context.getString(
            R.string.format_stok_kasir,
            produk.stok
        )

        // KONDISI STOK
        val stokTersedia = produk.stok > 0

        holder.btnTambah.isEnabled = stokTersedia

        holder.btnTambah.text = if (stokTersedia) {
            context.getString(R.string.kasir_tambah)
        } else {
            context.getString(R.string.kasir_stok_habis)
        }

        // TOMBOL TAMBAH KE KERANJANG
        holder.btnTambah.setOnClickListener {
            if (produk.stok > 0) {
                onTambah(produk)
            }
        }
    }

    override fun getItemCount(): Int {
        return daftarProduk.size
    }

    // MEMPERBARUI DAFTAR PRODUK
    fun updateData(dataBaru: ArrayList<Produk>) {
        daftarProduk = dataBaru
        notifyDataSetChanged()
    }
}
