package service;

import Common.CommonConstants;
import Common.CommonUtils;
import core.ResponseWrapper;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.MediaType;
import model.user.User;
import org.json.JSONArray;
import org.json.JSONObject;
import utils.users.UsersDbImplementations;
import utils.JwtUtil;
import utils.PasswordUtil;

import java.net.http.HttpRequest;

public class AuthService {

    public Response register(JSONObject userData) {
        try {
           
            // System.out.println("Registration attempt with data: " + userData.toString());
            
            // Validate required fields
            if (!userData.has("email") || !userData.has("password") || 
                !userData.has("name") || !userData.has("phone")) {
                return ResponseWrapper.error(
                    Response.Status.BAD_REQUEST, 
                    "Missing required fields: name, email, password, phone"
                );
            }
            
            // Check if email already exists
            User existingUser = UsersDbImplementations.getUserByEmail(userData.getString("email"));
            if (existingUser != null) {
                return ResponseWrapper.error(
                    Response.Status.CONFLICT, 
                    "Email already exists. Please use a different email."
                );
            }
            
            // Extract password and hash it
            String password = userData.getString("password");
            String passwordHash = PasswordUtil.hashPassword(password);
            
            // Create a new User object
            User user = new User();
            user.setName(userData.getString("name"));
            user.setEmail(userData.getString("email"));
            user.setPhone(userData.getString("phone"));
            
            // Convert role string to integer
            String roleStr = userData.optString("role", "Staff");
            int roleInt = convertRoleToInt(roleStr);
            user.setRole(roleInt);
            
            System.out.println("User object created: " + user.getName() + ", Role: " + user.getRole());
            
            // Save user to database with password hash
            User addedUser = UsersDbImplementations.addUser(user, passwordHash);
            addedUser.setRoleFormatted(convertRoleToString(addedUser.getRole()));

            return ResponseWrapper.success(
                    Response.Status.CREATED,
                    "User registered successfully",
                    addedUser,
                    "user"
            );

        } catch (Exception e) {
            e.printStackTrace();
            
            // Handle specific database errors
            String errorMessage = e.getMessage();
            if (errorMessage != null) {
                if (errorMessage.contains("Duplicate entry") && errorMessage.contains("email")) {
                    return ResponseWrapper.error(
                        Response.Status.CONFLICT, 
                        "Email already exists. Please use a different email."
                    );
                } else if (errorMessage.contains("Duplicate entry") && errorMessage.contains("PHONE")) {
                    return ResponseWrapper.error(
                        Response.Status.CONFLICT, 
                        "Phone number already exists. Please use a different phone number."
                    );
                }
            }
            
            return ResponseWrapper.error(
                Response.Status.BAD_REQUEST, 
                "Registration failed: " + errorMessage
            );
        }
    }
    
    public Response login(JSONObject loginData, HttpServletRequest request, HttpServletResponse response) {
        try {
            // Validate required fields
            if (!loginData.has("email") || !loginData.has("password")) {
                return ResponseWrapper.error(
                    Response.Status.BAD_REQUEST, 
                    "Missing required fields: email and password"
                );
            }
            
            String email = loginData.getString("email");
            String password = loginData.getString("password");
            
            // Verify credentials
            User user = UsersDbImplementations.getUserByEmail(email);
            
            if (user == null) {
                return ResponseWrapper.error(
                    Response.Status.UNAUTHORIZED, 
                    "Invalid email or password"
                );
            }
            
            // Verify password
            boolean isPasswordValid = UsersDbImplementations.verifyPassword(email, password);
            
            if (!isPasswordValid) {
                return ResponseWrapper.error(
                    Response.Status.UNAUTHORIZED, 
                    "Invalid email or password"
                );
            }
            
            // Generate JWT token
//            String token = JwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole());

            // Create login response with user and token
            JSONObject loginResponse = new JSONObject();

            // Add user data
            JSONObject userJson = new JSONObject();
            userJson.put("user_id", user.getUserId());
            userJson.put("name", user.getName());
            userJson.put("email", user.getEmail());
            userJson.put("phone", user.getPhone());
            userJson.put("role", user.getRole());
            userJson.put("role_name", convertRoleToString(user.getRole()));

            loginResponse.put("user", userJson);
            loginResponse.put("token", "token");
            loginResponse.put("expiresIn", "24h");

            // Return as string since we're building JSON manually
            JSONObject responsePayload = new JSONObject();
            responsePayload.put(CommonConstants.RESPONSE_NODE_CODE, 200);
            responsePayload.put(CommonConstants.RESPONSE_NODE_MESSAGE, "Login successful");
            responsePayload.put("data", loginResponse);


            RequestDispatcher rd = request.getRequestDispatcher("/html/jsp/main.jsp");
            request.setAttribute("userData", userJson);
            rd.forward(request, response);
            return null;

//            return Response.status(Response.Status.OK)
//                    .type(MediaType.APPLICATION_JSON)
//                    .entity(responsePayload.toString())
//                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                Response.Status.BAD_REQUEST, 
                "Login failed: " + e.getMessage()
            );
        }
    }
    
    // Helper method to convert role string to integer
    public static int convertRoleToInt(String role) {
        switch (role) {
            case "Super Admin":
                return 1;
            case "Franchise admin":
                return 2;
            case "Staff":
                return 3;
            default:
                return 3; // Default to STAFF
        }
    }
    
    // Helper method to convert role integer to string
    public static String convertRoleToString(int role) {
        switch (role) {
            case 1:
                return "Super Admin";
            case 2:
                return "Franchise admin";
            case 3:
                return "Staff";
            default:
                return "Staff";
        }
    }
}