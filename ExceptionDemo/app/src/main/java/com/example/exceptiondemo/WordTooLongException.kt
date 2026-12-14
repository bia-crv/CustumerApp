package com.example.exceptiondemo

open class WordTooLongException(message: String) : Exception(message)
class DetailedWordTooLongException(message: String) : WordTooLongException(message)