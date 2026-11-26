
package com.example.pelantapipastry

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pelantapipastry.databinding.ItemRiwayatPenjualanBinding
import java.text.NumberFormat
import java.util.Locale

class RiwayatPenjualanAdapter(
    private val daftarPenjualan: List<Penjualan>,
    private val onItemClick: (Penjualan) -> Unit
) : RecyclerView.Adapter<RiwayatPenjualanAdapter.PenjualanViewHolder>() {

    inner class PenjualanViewHolder(
        val binding: ItemRiwayatPenjualanBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PenjualanViewHolder {
        val binding = ItemRiwayatPenjualanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PenjualanViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PenjualanViewHolder,
        position: Int
    ) {
        val penjualan = daftarPenjualan[position]
        val context = holder.itemView.context

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        with(holder.binding) {
            tvNomorTransaksi.text = context.getString(
                R.string.format_nomor_transaksi,
                penjualan.nomorTransaksi
            )

            tvTanggalPenjualan.text = penjualan.tanggalTransaksi

            tvTotalPenjualan.text =
                formatRupiah.format(penjualan.totalPembayaran)

            tvUangDiterima.text =
                formatRupiah.format(penjualan.uangDiterima)

            tvKembalianPenjualan.text =
                formatRupiah.format(penjualan.kembalian)

            root.setOnClickListener {
                onItemClick(penjualan)
            }
        }
    }

    override fun getItemCount(): Int = daftarPenjualan.size
}
