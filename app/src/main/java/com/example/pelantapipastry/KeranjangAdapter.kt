
package com.example.pelantapipastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class KeranjangAdapter(
    private val daftarKeranjang: ArrayList<ItemKeranjang>,
    private val onKeranjangBerubah: () -> Unit
) : RecyclerView.Adapter<KeranjangAdapter.KeranjangViewHolder>() {

    class KeranjangViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNamaProdukKeranjang)

        val tvHarga: TextView =
            itemView.findViewById(R.id.tvHargaProdukKeranjang)

        val tvJumlah: TextView =
            itemView.findViewById(R.id.tvJumlahProdukKeranjang)

        val tvSubtotal: TextView =
            itemView.findViewById(R.id.tvSubtotalProdukKeranjang)

        val btnTambah: MaterialButton =
            itemView.findViewById(R.id.btnTambahJumlah)

        val btnKurangi: MaterialButton =
            itemView.findViewById(R.id.btnKurangiJumlah)

        val btnHapus: ImageButton =
            itemView.findViewById(R.id.btnHapusItem)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): KeranjangViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_keranjang, parent, false)

        return KeranjangViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: KeranjangViewHolder,
        position: Int
    ) {
        val item = daftarKeranjang[position]
        val context = holder.itemView.context

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        // INFORMASI PRODUK
        holder.tvNama.text = item.produk.namaProduk

        holder.tvHarga.text = context.getString(
            R.string.format_harga_produk,
            formatRupiah.format(item.produk.harga)
        )

        holder.tvJumlah.text = item.jumlah.toString()

        holder.tvSubtotal.text = context.getString(
            R.string.format_subtotal_keranjang,
            formatRupiah.format(item.subtotal)
        )

        // TOMBOL KURANGI JUMLAH
        holder.btnKurangi.isEnabled = item.jumlah > 1

        holder.btnKurangi.setOnClickListener {
            val posisi = holder.bindingAdapterPosition

            if (posisi != RecyclerView.NO_POSITION) {
                val itemAktif = daftarKeranjang[posisi]

                if (itemAktif.jumlah > 1) {
                    itemAktif.jumlah--

                    notifyItemChanged(posisi)
                    onKeranjangBerubah()
                }
            }
        }

        // TOMBOL TAMBAH JUMLAH
        holder.btnTambah.isEnabled =
            item.jumlah < item.produk.stok

        holder.btnTambah.setOnClickListener {
            val posisi = holder.bindingAdapterPosition

            if (posisi != RecyclerView.NO_POSITION) {
                val itemAktif = daftarKeranjang[posisi]

                if (itemAktif.jumlah < itemAktif.produk.stok) {
                    itemAktif.jumlah++

                    notifyItemChanged(posisi)
                    onKeranjangBerubah()
                }
            }
        }

        // TOMBOL HAPUS ITEM
        holder.btnHapus.setOnClickListener {
            val posisi = holder.bindingAdapterPosition

            if (posisi != RecyclerView.NO_POSITION) {
                daftarKeranjang.removeAt(posisi)

                notifyItemRemoved(posisi)
                onKeranjangBerubah()
            }
        }
    }

    override fun getItemCount(): Int {
        return daftarKeranjang.size
    }
}
