/**
 * Crea una sola conexión con la API para toda la app (patrón Singleton, como en clase).
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // Dirección de la API. Tiene que acabar en "/".
    // - API de prueba en este ordenador, vista desde el emulador: http://10.0.2.2:2080/
    // - API real del grupo (red de clase):                       http://192.168.97.62:2080/
    private static final String BASE_URL = "http://192.168.97.62:2080/";
    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}