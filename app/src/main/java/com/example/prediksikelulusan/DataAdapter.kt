package com.example.prediksikelulusan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DataAdapter(
    private val onClick: (DataModel) -> Unit
) : RecyclerView.Adapter<DataAdapter.DataViewHolder>() {

    private val dataList = mutableListOf<DataModel>()

    class DataViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNim: TextView =
            itemView.findViewById(R.id.tvNim)

        val tvIpk: TextView =
            itemView.findViewById(R.id.tvIpkItem)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DataViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_data, parent, false)

        return DataViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: DataViewHolder,
        position: Int
    ) {

        val data = dataList[position]

        holder.tvNim.text = "NIM: ${data.nim}"
        holder.tvIpk.text = "IPK: ${data.ipk}"

        holder.itemView.setOnClickListener {
            onClick(data)
        }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    fun setData(newData: List<DataModel>) {
        dataList.clear()
        dataList.addAll(newData)
        notifyDataSetChanged()
    }
}
