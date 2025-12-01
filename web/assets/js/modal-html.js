

function ModelHtml(){};

ModelHtml.loginModalHtml = `
    <div class="auth-container">
        <div class="auth-right">
            <div class="login-header-cont">
                <p class="form-subtitle" id="signin-subtitle">Sign in to access your account</p>
                <button class="modal-close" onclick="hideLoginModal()"> x </button>
            </div>

            <div class="error-message" id="signin-error"></div>
            
            <div id="credential-container">
                <div class="form-group">
                    <label for="signin-email" id="signin-email-label">Email Address</label>
                    <input type="email" id="signin-email" placeholder="you@example.com" required>
                </div>

                <div class="form-group">
                    <label for="signin-password" id="signin-password-label">Password</label>
                    <div class="password-wrapper">
                        <input type="password" id="signin-password" placeholder="••••••••" required>
                        <button type="button" class="password-toggle" onclick="togglePassword()">👁️</button>
                    </div>
                </div>

                <button class="btn-submit" id="signin-btn" onclick="login()">Sign In</button>
            </div>
        </div>
    </div>
`;


ModelHtml.addUserModal = `
    <div class="modal-content">
        <div class="modal-header">
            <h3>Add New User</h3>
        </div>
        <div">
            <div class="form-group">
                <label>Name</label>
                <input type="text" key="name" id="user-name" placeholder="Enter name" required>
            </div>
            <div class="form-group">
                <label>Role</label>
                <select id="user-role" required key="role">
                    <option value="">Select Role</option>
                    <option value="Super Admin">Super admin</option>
                    <option value="Staff">Staff</option>
                </select>
            </div>
            <div class="form-group">
                <label>Email</label>
                <input key="email" type="email" id="user-email" placeholder="email@example.com" required>
            </div>
            <div class="form-group">
                <label>Set password</label>
                <input key="password" type="password" id="password" placeholder="••••••••" required>
            </div>
            <div class="form-group">
                <label>Phone Number</label>
                <input key="phone" type="tel" id="user-phone" placeholder="+91 98765 43210">
            </div>
            <div class="modal-actions">
                <button type="button" class="btn-cancel" onclick="closeModal('user-modal')">Cancel</button>
                <button type="submit" class="btn-primary" onclick="registerUser()">Add User</button>
            </div>
        </div>
    </div>
`;



ModelHtml.editUserModal = `
    <div class="modal-content">
        <div class="modal-header">
            <h3>Edit user</h3>
        </div>
        <div">
            <div class="form-group">
                <label>Name</label>
                <input type="text" key="name" id="user-name" placeholder="Enter name" required>
            </div>
            <div class="form-group">
                <label>Role</label>
                <select id="user-role" required key="role">
                    <option value="">Select Role</option>
                    <option value="Super Admin">Super admin</option>
                    <option value="Staff">Staff</option>
                </select>
            </div>
            <div class="form-group">
                <label>Email</label>
                <input key="email" type="email" id="user-email" placeholder="email@example.com" disable>
            </div>
            <div class="form-group">
                <label>Phone Number</label>
                <input key="phone" type="tel" id="user-phone" placeholder="+91 98765 43210">
            </div>
            <div class="modal-actions">
                <button type="button" class="btn-cancel" onclick="closeModal('edit-user-modal')">Cancel</button>
                <button class="btn-primary" id="edit-user-save">Save</button>
            </div>
        </div>
    </div>
`;