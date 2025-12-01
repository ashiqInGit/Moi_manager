package service;

import Common.CommonUtils;
import core.ResponseWrapper;
import jakarta.ws.rs.core.Response;
import model.user.User;
import org.json.JSONObject;
import utils.users.UsersDbImplementations;
import utils.PasswordUtil;
import java.util.List;


public class UsersService {

    public Response addUser(JSONObject user) {
        try {
            // Check if password is provided
            String password = null;
            String passwordHash = null;
            
            if (user.has("password")) {
                password = user.getString("password");
                passwordHash = PasswordUtil.hashPassword(password);
                user.remove("password"); // Remove password from JSON before converting to User object
            }
            
            // Convert JSON to User object
            User userObject = CommonUtils.jsonToObject(user.toString(), User.class);
            
            // Add user with password hash
            User addedUser;
            if (passwordHash != null) {
                addedUser = UsersDbImplementations.addUser(userObject, passwordHash);
            } else {
                // If no password provided, generate a default one or throw error
                throw new Exception("Password is required");
            }

            return ResponseWrapper.success(
                    Response.Status.CREATED,
                    "User added successfully",
                    addedUser,
                    "user"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                Response.Status.BAD_REQUEST, 
                "Failed to add user: " + e.getMessage()
            );
        }
    }

    public Response getAllUsers() {
    try {
        List<User> users = UsersDbImplementations.getAllUsers();

        return ResponseWrapper.success(
                Response.Status.OK,
                "Users retrieved successfully",
                users,
                "users"
        );

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseWrapper.error(
            Response.Status.INTERNAL_SERVER_ERROR, 
            "Failed to retrieve users: " + e.getMessage()
        );
    }
}

    public Response getUserById(Long userId) {
        try {
            User user = UsersDbImplementations.getUserById(userId);
            
            if (user == null) {
                return ResponseWrapper.error(
                    Response.Status.NOT_FOUND, 
                    "User not found"
                );
            }
            user.setRoleFormatted(AuthService.convertRoleToString(user.getRole()));
            return ResponseWrapper.success(
                    Response.Status.OK,
                    "User retrieved successfully",
                    user,
                    "user"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                Response.Status.NOT_FOUND, 
                "User not found: " + e.getMessage()
            );
        }
    }

    public Response updateUser(Long userId, JSONObject userData) {
        try {
            // Handle password update if provided
            if (userData.has("password")) {
                String password = userData.getString("password");
                String passwordHash = PasswordUtil.hashPassword(password);
                UsersDbImplementations.updatePassword(userId, passwordHash);
                userData.remove("password");
            }
            userData.put("role", AuthService.convertRoleToInt(userData.optString("role")));

            User userObject = CommonUtils.jsonToObject(userData.toString(), User.class);
            userObject.setUserId(userId);
            
            User updatedUser = UsersDbImplementations.updateUser(userObject);
            updatedUser.setRoleFormatted(AuthService.convertRoleToString(updatedUser.getRole()));
            
            return ResponseWrapper.success(
                    Response.Status.OK,
                    "User updated successfully",
                    updatedUser,
                    "user"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                Response.Status.BAD_REQUEST, 
                "Failed to update user: " + e.getCause()
            );
        }
    }

    public Response deleteUser(Long userId) {
        try {
            boolean deleted = UsersDbImplementations.deleteUser(userId);
            
            if (!deleted) {
                return ResponseWrapper.error(
                    Response.Status.NOT_FOUND, 
                    "User not found"
                );
            }
            
            return ResponseWrapper.success(
                    Response.Status.OK,
                    "User deleted successfully",
                    null,
                    null
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseWrapper.error(
                Response.Status.INTERNAL_SERVER_ERROR, 
                "Failed to delete user: " + e.getMessage()
            );
        }
    }
}