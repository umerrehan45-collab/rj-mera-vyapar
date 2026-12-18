package com.example

import com.example.data.TransactionType
import com.example.data.VyaparLineItem
import com.example.data.VyaparTransaction
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testPreviousSoldRatesQuery() {
    val txs = listOf(
      VyaparTransaction(
        id = "tx1",
        txType = TransactionType.SALE.name,
        partyId = "p1",
        partyName = "Ali Traders",
        dateKey = "2026-12-10",
        lineItems = listOf(
          VyaparLineItem(itemId = "i1", itemName = "Chocolate Cake", qty = 2.0, rate = 200.0, lineTotal = 400.0)
        )
      ),
      VyaparTransaction(
        id = "tx2",
        txType = TransactionType.SALE.name,
        partyId = "p1",
        partyName = "Ali Traders",
        dateKey = "2026-12-15",
        lineItems = listOf(
          VyaparLineItem(itemId = "i1", itemName = "Chocolate Cake", qty = 1.0, rate = 220.0, lineTotal = 220.0)
        )
      ),
      VyaparTransaction(
        id = "tx3",
        txType = TransactionType.SALE.name,
        partyId = "p2",
        partyName = "Other Customer",
        dateKey = "2026-12-17",
        lineItems = listOf(
          VyaparLineItem(itemId = "i1", itemName = "Chocolate Cake", qty = 5.0, rate = 250.0, lineTotal = 1250.0)
        )
      )
    )

    val cleanCustomer = "Ali Traders"
    val cleanItem = "Chocolate Cake"

    val prevRates = txs
      .filter { tx ->
        tx.activeRecord() && tx.resolvedType() == TransactionType.SALE &&
          tx.partyName.equals(cleanCustomer, ignoreCase = true)
      }
      .sortedByDescending { it.dateKey }
      .flatMap { tx ->
        tx.lineItems
          .filter { it.itemName.equals(cleanItem, ignoreCase = true) }
          .map { Pair(tx.dateKey, it.rate) }
      }
      .take(5)

    assertEquals(2, prevRates.size)
    assertEquals(220.0, prevRates[0].second, 0.001) // newest first
    assertEquals("2026-12-15", prevRates[0].first)
    assertEquals(200.0, prevRates[1].second, 0.001)
    assertEquals("2026-12-10", prevRates[1].first)
  }

  @Test
  fun testNoPreviousRateWhenNotSoldBefore() {
    val txs = emptyList<VyaparTransaction>()
    val cleanCustomer = "New Customer"
    val cleanItem = "Biscuits"

    val prevRates = txs
      .filter { tx ->
        tx.activeRecord() && tx.resolvedType() == TransactionType.SALE &&
          tx.partyName.equals(cleanCustomer, ignoreCase = true)
      }
      .sortedByDescending { it.dateKey }
      .flatMap { tx ->
        tx.lineItems
          .filter { it.itemName.equals(cleanItem, ignoreCase = true) }
          .map { Pair(tx.dateKey, it.rate) }
      }
      .take(5)

    assertTrue(prevRates.isEmpty())
  }
}

