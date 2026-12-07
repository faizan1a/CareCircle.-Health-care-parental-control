package com.example.carecircleparentapp.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.carecircleparentapp.Activities.ChildDetailsActivity
import com.example.carecircleparentapp.R
import com.example.carecircleparentapp.databinding.ChildItemRvDesignBinding
import com.example.carecircleparentapp.modals.ChildMostUsedApp
import com.example.carecircleparentapp.utils.FirebaseUtils.parentId
import com.example.carecircleparentapp.utils.TimeFormat.formatMillis
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ChildrenAdapter(val context: Context, val childList: ArrayList<ChildMostUsedApp>) :
    RecyclerView.Adapter<ChildrenAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ChildItemRvDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val child = childList[position]
        holder.binding.childName.text = child.childName
        holder.binding.mostUsedApp.text = child.mostUsedAppName
        holder.binding.mostUsedAppTime.text = formatMillis(child.mostUsedMillis)
        holder.binding.screenTime.text = formatMillis(child.totalScreenTimeMillis)

        holder.binding.root.setOnClickListener {
            val intent = Intent(context, ChildDetailsActivity::class.java)
            intent.putExtra("childId", child.childId)
            intent.putExtra("childName", child.childName)
            context.startActivity(intent)
        }
        holder.binding.menuButton.setOnClickListener {
            showDeleteMenu(context, holder.binding.menuButton, child)

        }
    }

    private fun showDeleteMenu(context: Context, view: View, child: ChildMostUsedApp) {
        val menu = PopupMenu(context, view)
        menu.inflate(R.menu.delete_menu)
        menu.show()
        menu.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.deleteButton -> {
                    val db = FirebaseFirestore.getInstance()
                    val parentId = FirebaseAuth.getInstance().currentUser!!.uid
                    val childDocRef = db.collection("children_data").document(child.childId)

                    // Step 1: Delete all subcollections of the child
                    childDocRef.collection("parent").get().addOnSuccessListener { parentDocs ->
                        for (doc in parentDocs) {
                            childDocRef.collection("parent").document(doc.id).delete()
                        }
                    }
                    childDocRef.collection("eye_blink_logs").get().addOnSuccessListener { logs ->
                        for (doc in logs) {
                            childDocRef.collection("eye_blink_logs").document(doc.id).delete()
                        }
                    }
                    childDocRef.collection("ice_servers").get().addOnSuccessListener { servers ->
                        for (doc in servers) {
                            childDocRef.collection("ice_servers").document(doc.id).delete()
                        }
                    }

                    childDocRef.collection("restricted_apps").get().addOnSuccessListener { restricted ->
                        for (doc in restricted) {
                            childDocRef.collection("restricted_apps").document(doc.id).delete()
                        }
                    }

                    childDocRef.collection("deviceInfo").get().addOnSuccessListener { alerts ->
                        for (doc in alerts) {
                            childDocRef.collection("deviceInfo").document(doc.id).delete()
                        }
                    }
                    childDocRef.collection("signaling").get().addOnSuccessListener { alerts ->
                        for (doc in alerts) {
                            childDocRef.collection("signaling").document(doc.id).delete()
                        }
                    }


                    // Step 2: Delete the main child document after subcollections are cleared
                    childDocRef.delete().addOnSuccessListener {
                        // Step 3: Remove from parent's children collection
                        db.collection("parents")
                            .document(parentId)
                            .collection("children")
                            .document(child.childId)
                            .delete()
                            .addOnSuccessListener {
                                val position = childList.indexOf(child)
                                if (position != -1) {
                                    childList.removeAt(position)
                                    notifyItemRemoved(position)
                                }
                                Toast.makeText(context, "Child Deleted", Toast.LENGTH_SHORT).show()
                            }
                    }
                    true
                }
                else -> false
            }
        }

    }

    override fun getItemCount(): Int {
        return childList.size
    }

    inner class ViewHolder(val binding: ChildItemRvDesignBinding) :
        RecyclerView.ViewHolder(binding.root)
}