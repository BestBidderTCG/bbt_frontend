package com.gps_g6.bestbiddertcg.feature.wallet.data

import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.PaymentCardApi
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.WalletApi
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.PaymentCardRequestDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.TopUpRequestDto
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.HeldBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.HeldBid
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCard
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletTransaction
import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class WalletRepositoryImpl(
    private val walletApi: WalletApi,
    private val paymentCardApi: PaymentCardApi
) : WalletRepository {

    override suspend fun getBalance(): WalletBalance =
        WalletBalance(
            amount = walletApi.getBalance().balance
        )

    override suspend fun getHeldBalance(): HeldBalance {
        val response = walletApi.getHeldBalance()

        return HeldBalance(
            total = response.total,
            bids = response.bids.map { bid ->
                HeldBid(
                    auctionId = bid.auctionId,
                    cardName = bid.cardName,
                    cardImage = bid.cardImage,
                    amount = bid.amount,
                    endsAt = bid.endsAt
                )
            }
        )
    }

    override suspend fun getTransactions(): List<WalletTransaction> =
        walletApi.getTransactions().map { transaction ->
            WalletTransaction(
                id = transaction.id,
                type = transaction.type,
                amount = transaction.amount,
                balanceAfter = transaction.balanceAfter,
                description = transaction.description,
                createdAt = transaction.createdAt
            )
        }

    override suspend fun topUp(amount: Double): WalletTransaction {
        val response = walletApi.topUp(
            TopUpRequestDto(amount = amount)
        )

        return WalletTransaction(
            id = response.id,
            type = response.type,
            amount = response.amount,
            balanceAfter = response.balanceAfter,
            description = response.description,
            createdAt = response.createdAt
        )
    }

    override suspend fun getPaymentCard(): PaymentCard? {
        return try {
            paymentCardApi.getPaymentCard().toDomain()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: HttpException) {
            if (exception.code() == 404) {
                null
            } else {
                throw exception
            }
        }
    }

    override suspend fun registerPaymentCard(
        input: PaymentCardInput
    ): PaymentCard =
        paymentCardApi.registerPaymentCard(input.toRequest()).toDomain()

    override suspend fun updatePaymentCard(
        input: PaymentCardInput
    ): PaymentCard =
        paymentCardApi.updatePaymentCard(input.toRequest()).toDomain()

    override suspend fun deletePaymentCard() {
        paymentCardApi.deletePaymentCard()
    }

    private fun PaymentCardInput.toRequest() = PaymentCardRequestDto(
        cardNumber = cardNumber,
        holderName = holderName,
        expiryMonth = expiryMonth,
        expiryYear = expiryYear,
        cvv = cvv
    )

    private fun com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.PaymentCardDto.toDomain() =
        PaymentCard(
            holderName = holderName,
            maskedNumber = maskedNumber,
            expiryMonth = expiryMonth,
            expiryYear = expiryYear
        )
}
