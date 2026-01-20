package com.example.mediatest.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.qweather.sdk.bean.base.Code;
import com.qweather.sdk.bean.base.Lang;
import com.qweather.sdk.bean.base.Unit;
import com.qweather.sdk.bean.geo.GeoBean;
import com.qweather.sdk.bean.weather.WeatherNowBean;
import com.qweather.sdk.view.QWeather;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class WeatherUtils {

    public static void queryWeather(Activity activity, TextView weatherText, TextView locationText) {
        LocationManager locationManager = (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE);
        LocationListener locationListener = new LocationListener() {
            @SuppressLint({"CheckResult", "DefaultLocale"})
            @Override
            public void onLocationChanged(@NonNull Location location) {
                String latitudeStr = String.format("%.2f", location.getLatitude());
                String longitudeStr = String.format("%.2f", location.getLongitude());
                queryGeoLocation(activity, longitudeStr, latitudeStr)
                        .flatMap(geoLocation -> {
                            if (geoLocation != null) {
                                String cityId = geoLocation.getId();
                                SharedPreferencesUtils.putString(activity.getApplicationContext(), "wc", geoLocation.getAdm1() + " · " + geoLocation.getAdm2() + " · " + geoLocation.getName());
                                return queryWeatherNow(activity, cityId);
                            } else {
                                return Single.error(new Exception("Geo location not found"));
                            }
                        })
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                weatherData -> updateWeatherUI(activity, weatherData, weatherText, locationText),
                                throwable -> {
                                }
                        );
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
            }
        };
        try {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2000,
                    0,
                    locationListener
            );
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private static Single<GeoBean.LocationBean> queryGeoLocation(Activity activity, String longitude, String latitude) {
        return Single.create(emitter -> {
            String loc = longitude + "," + latitude;
            QWeather.getGeoCityLookup(activity, loc, new QWeather.OnResultGeoListener() {
                @Override
                public void onError(Throwable e) {
                    emitter.onError(e);
                }

                @Override
                public void onSuccess(GeoBean geoBeanResult) {
                    if (geoBeanResult != null && geoBeanResult.getLocationBean() != null && !geoBeanResult.getLocationBean().isEmpty()) {
                        emitter.onSuccess(geoBeanResult.getLocationBean().get(0));
                    } else {
                        emitter.onError(new Exception("No location data found"));
                    }
                }
            });
        });
    }

    private static Single<WeatherNowBean> queryWeatherNow(Activity activity, String cityId) {
        return Single.create(emitter -> {
            QWeather.getWeatherNow(activity, cityId, Lang.ZH_HANS, Unit.METRIC, new QWeather.OnResultWeatherNowListener() {
                @Override
                public void onError(Throwable e) {
                    emitter.onError(e);
                }

                @Override
                public void onSuccess(WeatherNowBean weatherBean) {
                    if (weatherBean != null && weatherBean.getCode() == Code.OK) {
                        emitter.onSuccess(weatherBean);
                    } else {
                        emitter.onError(new Exception("Failed to get weather data"));
                    }
                }
            });
        });
    }

    @SuppressLint("SetTextI18n")
    private static void updateWeatherUI(Context context, WeatherNowBean weatherData, TextView weatherText, TextView locationText) {
        if (weatherData != null) {
            WeatherNowBean.NowBaseBean now = weatherData.getNow();
            String wt = now.getText();
            String temperature = now.getTemp() + "℃";
            if (weatherText != null) {
                weatherText.setText(temperature + " · " + wt);
            }
            if (locationText != null) {
                locationText.setText(SharedPreferencesUtils.getString(context, "wc", "null"));
            }
        }
    }
}
