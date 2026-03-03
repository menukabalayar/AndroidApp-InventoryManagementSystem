package com.example.c37b.data.repository

import com.example.c37b.data.models.Product
import com.example.c37b.data.models.Transaction
import com.example.c37b.data.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class InventoryRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()
    private val productsRef = db.getReference("products")
    private val usersRef = db.getReference("users")
    private val transactionsRef = db.getReference("transactions")

    // --- Authentication ---
    fun getCurrentUser() = auth.currentUser

    suspend fun register(name: String, email: String, password: String): Result<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("User creation failed")
            val user = User(uid, name, email)
            usersRef.child(uid).setValue(user).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() = auth.signOut()

    // --- Products ---
    fun getProducts(): Flow<List<Product>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val products = snapshot.children.mapNotNull { it.getValue(Product::class.java) }
                trySend(products)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        productsRef.addValueEventListener(listener)
        awaitClose { productsRef.removeEventListener(listener) }
    }

    suspend fun addProduct(product: Product): Result<Unit> {
        return try {
            val key = productsRef.push().key ?: throw Exception("Couldn't get key")
            val newProduct = product.copy(id = key)
            productsRef.child(key).setValue(newProduct).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            productsRef.child(product.id).setValue(product).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            productsRef.child(productId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Transactions & Stock ---
    suspend fun updateStock(productId: String, productName: String, currentQty: Int, change: Int, type: String): Result<Unit> {
        return try {
            val newQty = currentQty + change
            if (newQty < 0) throw Exception("Stock cannot be negative")
            
            productsRef.child(productId).child("quantity").setValue(newQty).await()
            
            val transKey = transactionsRef.push().key ?: throw Exception("Error generating key")
            val transaction = Transaction(transKey, productId, productName, kotlin.math.abs(change), type)
            transactionsRef.child(transKey).setValue(transaction).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getTransactions(): Flow<List<Transaction>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Transaction::class.java) }
                    .sortedByDescending { it.timestamp }
                trySend(list)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        transactionsRef.addValueEventListener(listener)
        awaitClose { transactionsRef.removeEventListener(listener) }
    }
}
