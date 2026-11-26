
package com.example.pelantapipastry

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pelantapipastry.databinding.ItemDetailPenjualanBinding
import java.text.NumberFormat
import java.util.Locale

class DetailPenjualanAdapter(
    private val daftarDetail: List<DetailPenjualan>
) : RecyclerView.Adapter<DetailPenjualanAdapter.DetailViewHolder>() {

    inner class DetailViewHolder(
        val binding: ItemDetailPenjualanBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DetailViewHolder {
        val binding = ItemDetailPenjualanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DetailViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: DetailViewHolder,
        position: Int
    ) {
        val detail = daftarDetail[position]
        val context = holder.itemView.context

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        with(holder.binding) {
            tvNamaProdukDetailPenjualan.text = detail.namaProduk

            tvHargaProdukDetailPenjualan.text = context.getString(
                R.string.detail_format_harga,
                formatRupiah.format(detail.hargaSatuan)
            )

            tvJumlahProdukDetailPenjualan.text = context.getString(
                R.string.detail_format_jumlah,
                detail.jumlah
            )

            tvSubtotalProdukDetailPenjualan.text = context.getString(
                R.string.detail_format_subtotal,
                formatRupiah.format(detail.subtotal)
            )
        }
    }

    override fun getItemCount(): Int = daftarDetail.size
}
