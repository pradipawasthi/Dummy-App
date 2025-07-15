package com.pradip.domain.commons

interface UseCase<in P, out R> {
    suspend operator fun invoke(params: P): R
}