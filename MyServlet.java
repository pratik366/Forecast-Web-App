package myPackage;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Scanner;
import java.util.Date;

import com.google.gson.Gson;
import com.google.gson.JsonObject;



/**
 * Servlet implementation class myServelt
 */
@WebServlet("/myServelt")
public class myServelt extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public myServelt() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// Setting api key
		String apiKey="f3297e0256843f7e7aed2af2dd17b6a1";
		//get the city name which user enter in textbox
		String city=request.getParameter("city");
		
		String encodedCity = URLEncoder.encode(city, "UTF-8");
		
		String apiurl="https://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&appid=" + apiKey;
		
		try {
				URI uri = new URI(apiurl);
				URL url = uri.toURL();

				//Reading the data from network
				HttpURLConnection connection=(HttpURLConnection) url.openConnection();
				connection.setRequestMethod("GET");// GET is use because we are getting info from browser
				
				InputStream inputStream=connection.getInputStream(); //just import and initialize stream because all data are comes stream by stream
				InputStreamReader reader=new InputStreamReader(inputStream);//get reader to read that stream like we use scanner
				
				//Every thing come from network must have to store in something
				// we cant take only string because string is immutable so we have to take StringBuilder
				
				StringBuilder responseContent=new StringBuilder();
				
				// To take input from reader, will create a scanner object
				Scanner scanner=new Scanner(reader) ;
				// we generally user System.in when we take user data from console
				// we take here Scanner(reader) because we take reader which reads from network
				
				while(scanner.hasNext()) {
					responseContent.append(scanner.nextLine());
				}
				scanner.close();
				
				//TypeCasting -Parse the JSON response to extract temperature, date, and humidity
				Gson gson=new Gson();
				JsonObject jsonObject=gson.fromJson(responseContent.toString(),JsonObject.class);
				
				//Date and Time
				long dateandtime=jsonObject.get("dt").getAsLong()*1000; // we multiply by thousand because we get value in miliseconds
				String date=new Date(dateandtime).toString();
				
				double temperaturekelvin=jsonObject.getAsJsonObject("main").get("temp").getAsInt();
				int tempraturecelsi= (int) (temperaturekelvin-273.15);
				
				int humidity=jsonObject.getAsJsonObject("main").get("humidity").getAsInt();
				
				double windspeed=jsonObject.getAsJsonObject("wind").get("speed").getAsDouble();
				
				String weather=jsonObject.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
				
				request.setAttribute("date",date);
				request.setAttribute("temprature", tempraturecelsi);
				request.setAttribute("Humidity", humidity);
				request.setAttribute("Windspeed", windspeed);
				request.setAttribute("Weather", weather);
				request.setAttribute("Weather Data",responseContent);
				request.setAttribute("city", city);
				
				connection.disconnect();
				
				//Now our truck is ready to send this to user but user only see html page so
				//we have to create jsp file which shows to user
				 
				request.getRequestDispatcher("index.jsp").forward(request, response);
			
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
	}

}
