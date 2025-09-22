package com.example.weatherapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.highsoft.highcharts.core.HIChartView
import org.json.JSONObject
import android.graphics.Color
import android.net.Uri

class DetailsActivity : AppCompatActivity() {
    private var tweetText: String = ""
    private var address: String = ""

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)

        val index = intent.getIntExtra("index", 0)
        address = intent.getStringExtra("address").toString()


        val frameLayout = findViewById<FrameLayout>(R.id.fragmentContainer)

        val tab1: LinearLayout = findViewById(R.id.tab1)
        val tab2: LinearLayout = findViewById(R.id.tab2)
        val tab3: LinearLayout = findViewById(R.id.tab3)

        val tab1Image: ImageView = findViewById(R.id.tab1Image)
        val tab2Image: ImageView = findViewById(R.id.tab2Image)
        val tab3Image: ImageView = findViewById(R.id.tab3Image)

        val tab1Text: TextView = findViewById(R.id.tab1Text)
        val tab2Text: TextView = findViewById(R.id.tab2Text)
        val tab3Text: TextView = findViewById(R.id.tab3Text)


        val dayViewLayoutDefault =
            layoutInflater.inflate(R.layout.activity_dayview, frameLayout, false)
        frameLayout.addView(dayViewLayoutDefault)
        setDayDetails()

        var todayBtn: LinearLayout = findViewById(R.id.todayColumnComponent)
        var weeklyBtn: LinearLayout = findViewById(R.id.weeklyColumnComponent)
        var weatherDataBtn: LinearLayout = findViewById(R.id.weatherDataColumnComponent)
        var xbutton: ImageButton = findViewById(R.id.XButtonComponent)

        todayBtn.setOnClickListener {
            tab1.setBackgroundColor(Color.parseColor("#ffffff"))
            tab2.setBackgroundColor(Color.parseColor("#121212"))
            tab3.setBackgroundColor(Color.parseColor("#121212"))

            tab1Image.setColorFilter(Color.parseColor("#ffffff"))
            tab2Image.setColorFilter(Color.parseColor("#9F9F9F"))
            tab3Image.setColorFilter(Color.parseColor("#9F9F9F"))

            tab1Text.setTextColor(Color.parseColor("#ffffff"))
            tab2Text.setTextColor(Color.parseColor("#9F9F9F"))
            tab3Text.setTextColor(Color.parseColor("#9F9F9F"))
            frameLayout.removeAllViews()
            val dayViewLayout =
                layoutInflater.inflate(R.layout.activity_dayview, frameLayout, false)
            frameLayout.addView(dayViewLayout)
            setDayDetails()
        }

        weeklyBtn.setOnClickListener {
            tab1.setBackgroundColor(Color.parseColor("#121212"))
            tab2.setBackgroundColor(Color.parseColor("#ffffff"))
            tab3.setBackgroundColor(Color.parseColor("#121212"))

            tab1Image.setColorFilter(Color.parseColor("#9F9F9F"))
            tab2Image.setColorFilter(Color.parseColor("#ffffff"))
            tab3Image.setColorFilter(Color.parseColor("#9F9F9F"))

            tab1Text.setTextColor(Color.parseColor("#9F9F9F"))
            tab2Text.setTextColor(Color.parseColor("#ffffff"))
            tab3Text.setTextColor(Color.parseColor("#9F9F9F"))
            frameLayout.removeAllViews()
            val chartViewLayout =
                layoutInflater.inflate(R.layout.activity_tempchart, frameLayout, false)
            frameLayout.addView(chartViewLayout)
            val chartView: HIChartView = findViewById(R.id.chartView)
            ChartActivity.setupChart(chartView)
        }

        weatherDataBtn.setOnClickListener {
            tab1.setBackgroundColor(Color.parseColor("#121212"))
            tab2.setBackgroundColor(Color.parseColor("#121212"))
            tab3.setBackgroundColor(Color.parseColor("#ffffff"))

            tab1Image.setColorFilter(Color.parseColor("#9F9F9F"))
            tab2Image.setColorFilter(Color.parseColor("#9F9F9F"))
            tab3Image.setColorFilter(Color.parseColor("#ffffff"))

            tab1Text.setTextColor(Color.parseColor("#9F9F9F"))
            tab2Text.setTextColor(Color.parseColor("#9F9F9F"))
            tab3Text.setTextColor(Color.parseColor("#ffffff"))
            frameLayout.removeAllViews()
            val gaugeChartLayout =
                layoutInflater.inflate(R.layout.activity_gaugechart, frameLayout, false)
            frameLayout.addView(gaugeChartLayout)
            val gaugeChartView: HIChartView = findViewById(R.id.gaugeChartView)
            GaugeChartActivity.setupChart(gaugeChartView, index)
        }

        xbutton.setOnClickListener {
            val tweetUrl = "https://twitter.com/intent/tweet?text=${Uri.encode(tweetText)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tweetUrl))
            startActivity(intent)
        }

        val backButton = findViewById<ImageButton>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }
    }

    fun extractCityAndState(input: String): String {
        val parts = input.split(",").map { it.trim() }
        return if (parts.size >= 2) {
            "${parts[0]}, ${parts[1]}"
        } else {
            input
        }
    }

    @SuppressLint("WrongViewCast")
    private fun setDayDetails() {
        val responseJson: JSONObject = JSONObject(WeatherApiResponseHolder.apiResponse)
        val currentObject = responseJson.getJSONObject("current")
        val currentValues = currentObject.getJSONObject("values")
        val coordinates = responseJson.getJSONObject("coordinates")
        val locationAddress = if (coordinates.has("address")) {
            coordinates.getString("address")
        } else {
            address
        }

        val location = extractCityAndState(locationAddress)

        tweetText =
            "Check out ${locationAddress}'s weather! It is ${currentValues.getDouble("temperature")}°F! #CSCI571WeatherSearch"


        val locationText: TextView = findViewById(R.id.locationText)
        locationText.setText(location)

        val windSpeedImage: ImageView = findViewById(R.id.windSpeedComponent)
        windSpeedImage.setImageResource(getWeatherIcon("wind_speed"))

        val pressureImage: ImageView = findViewById(R.id.pressureComponent)
        pressureImage.setImageResource(getWeatherIcon("pressure"))

        val precipitationImage: ImageView = findViewById(R.id.precipitationComponent)
        precipitationImage.setImageResource(getWeatherIcon("pouring"))

        val tempImage: ImageView = findViewById(R.id.temperatureComponent)
        tempImage.setImageResource(getWeatherIcon("ic_thermometer"))

        val forecastIconName = currentObject.getString("icon").lowercase().substringBeforeLast(".")
        val forecastImage: ImageView = findViewById(R.id.forecastComponent)
        forecastImage.setImageResource(getWeatherIcon(forecastIconName))

        val humidityImage: ImageView = findViewById(R.id.humidityComponent)
        humidityImage.setImageResource(getWeatherIcon("humidity"))

        val visibilityImage: ImageView = findViewById(R.id.visibilityComponent)
        visibilityImage.setImageResource(getWeatherIcon("visibility"))

        val cloudCoverImage: ImageView = findViewById(R.id.cloudCoverComponent)
        cloudCoverImage.setImageResource(getWeatherIcon("cloud_cover"))

        val uvImage: ImageView = findViewById(R.id.uvComponent)
        uvImage.setImageResource(getWeatherIcon("uv"))

        val windSpeedView: TextView = findViewById(R.id.windSpeedValue)
        windSpeedView.setText(currentValues.getDouble("windSpeed").toInt().toString() + "mph")

        val pressureView: TextView = findViewById(R.id.pressureValue)
        pressureView.setText(
            currentValues.getDouble("pressureSeaLevel").toInt().toString() + "inHg"
        )

        val precipitationView: TextView = findViewById(R.id.precipitationValue)
        precipitationView.setText(
            currentValues.getDouble("precipitationProbability").toInt().toString() + "%"
        )

        val tempView: TextView = findViewById(R.id.temperatureValue)
        tempView.setText(currentValues.getDouble("temperature").toInt().toString() + "°F")

        val forecastView: TextView = findViewById(R.id.forecastValue)
        forecastView.setText(currentObject.getString("forecast"))

        val humidityView: TextView = findViewById(R.id.humidityValue)
        humidityView.setText(currentValues.getDouble("humidity").toInt().toString() + "%")

        val visibilityView: TextView = findViewById(R.id.visibilityValue)
        visibilityView.setText(currentValues.getDouble("visibility").toInt().toString() + "mi")

        val cloudCoverView: TextView = findViewById(R.id.cloudCoverValue)
        cloudCoverView.setText(currentValues.getDouble("cloudCover").toInt().toString() + "%")

        val uvView: TextView = findViewById(R.id.uvValue)
        uvView.setText(currentValues.getDouble("uvIndex").toInt().toString() + "%")
    }

    fun getWeatherIcon(forecast: String): Int {
        return try {
            val drawableClass = R.drawable::class.java
            val field = drawableClass.getDeclaredField(forecast)
            field.getInt(null)
        } catch (e: Exception) {
            R.drawable.spinner
        }
    }
}