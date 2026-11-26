
package com.example.pelantapipastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RiwayatStokAdapter(
    private val daftarRiwayat: List<RiwayatStok>
) : RecyclerView.Adapter<RiwayatStokAdapter.RiwayatViewHolder>() {

    class RiwayatViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNama: TextView =
            itemView.findViewById(R.id.tvRiwayatNama)

        val tvJenis: TextView =
            itemView.findViewById(R.id.tvRiwayatJenis)

        val tvJumlah: TextView =
            itemView.findViewById(R.id.tvRiwayatJumlah)

        val tvTanggal: TextView =
            itemView.findViewById(R.id.tvRiwayatTanggal)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RiwayatViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat_stok, parent, false)

        return RiwayatViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: RiwayatViewHolder,
        position: Int
    ) {

        val riwayat = daftarRiwayat[position]
        val context = holder.itemView.context

        holder.tvNama.text = riwayat.namaProduk
        holder.tvJenis.text = riwayat.jenisTransaksi

        val tanda = if (
            riwayat.jenisTransaksi == context.getString(R.string.stok_masuk)
        ) {
            "+"
        } else {
            "-"
        }

        holder.tvJumlah.text = context.getString(
            R.string.format_jumlah_riwayat,
            tanda,
            riwayat.jumlah
        )

        holder.tvTanggal.text = context.getString(
            R.string.format_tanggal_riwayat,
            riwayat.tanggal
        )
    }

    override fun getItemCount(): Int {
        return daftarRiwayat.size
    }
}
