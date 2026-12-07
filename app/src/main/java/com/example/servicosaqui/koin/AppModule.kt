package com.example.servicosaqui.koin

import androidx.room.Room
import com.example.servicosaqui.clientservice.CepRepository
import com.example.servicosaqui.data.AppDatabase
import com.example.servicosaqui.data.FavoritoRepository
import com.example.servicosaqui.model.AnuncioDao
import com.example.servicosaqui.model.AuthRepository
import com.example.servicosaqui.viewmodels.AnuncioFormViewModel
import com.example.servicosaqui.viewmodels.AnunciosViewModel
import com.example.servicosaqui.viewmodels.CadastroViewModel
import com.example.servicosaqui.viewmodels.CatalogoViewModel
import com.example.servicosaqui.viewmodels.ContaViewModel
import com.example.servicosaqui.viewmodels.FavoritosViewModel
import com.example.servicosaqui.viewmodels.LoginViewModel
import com.example.servicosaqui.viewmodels.PerfilViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            get(),
            AppDatabase::class.java,
            "servicosaqui_database"
        ).build()
    }
    single { get<AppDatabase>().favoritoDao() }
    singleOf(::FavoritoRepository)
}

val appModule = module {
    singleOf(::AnuncioDao)
    singleOf(::CepRepository)
    singleOf(::AuthRepository)
    viewModelOf(::CatalogoViewModel)
    viewModelOf(::PerfilViewModel)
    viewModelOf(::AnunciosViewModel)
    viewModelOf(::AnuncioFormViewModel)
    viewModelOf(::FavoritosViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::CadastroViewModel)
    viewModelOf(::ContaViewModel)
}
