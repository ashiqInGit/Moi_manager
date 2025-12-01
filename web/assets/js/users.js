
function openUsersModule(){
    switchModule(Constants.MODULE.USERS);

    makeApiCall("/api/users", Constants.HTTP_METHODS.GET, undefined, function(response){
        if(response.code == 200){
            populateUserData(response.users);

        }else{
            console.log("Err occured");
        }
    
    });
}

function populateUserData(users){
    $("#users-table").empty();
    users.forEach(user => {
        $("#users-table").append(createUserRow(user));
    });
}


function appendUserData(user){
    $("#users-table").append(createUserRow(user));
}

function createUserRow(user) {
    let badgeClass = user.role_formatted.toLowerCase() === "admin" ? "admin" : "staff";

    return `
        <tr id="user_row_${user.user_id}">
            <td style="font-weight: 600;" key="name">${user.name}</td>
            <td key="role-badge"><span class="badge ${badgeClass}">${user.role_formatted}</span></td>
            <td key="email">${user.email}</td>
            <td key="phone">${user.phone}</td>
            ${
                userRole == 1
                ? `
                    <td>
                        <div class="action-buttons">
                            <button class="btn-icon edit" onclick="editUser(${user.user_id})">✏️</button>
                            <button class="btn-icon delete" onclick="deleteUser(${user.user_id})">🗑️</button>
                        </div>
                    </td>
                `
                : ``
            }
        </tr>
    `;
}

function addUser(){
    $("#user-modal").html(ModelHtml.addUserModal);
    show("user-modal");
}


function registerUser(){
    let user = {};
    let fields = $('#user-modal').find('input, select, #item_name');
	if(fields != undefined){
        for(let i=0; i<fields.length; i++){
            let key = $(fields[i]).attr('key');
            let value = $(fields[i]).val();
            user[key] = value;
        }
    }

    makeApiCall("/api/auth/register", Constants.HTTP_METHODS.POST, JSON.stringify(user), function(response){
        if(response.code == 201){
            appendUserData(response.user);
            closeModal('user-modal');
        }
    })
}



function openAddUserModal() {
    $('#user-modal').addClass('show');
    $('body').css('overflow', 'hidden');
}

function openAddEventModal() {
    $('#event-modal').addClass('show');
    $('body').css('overflow', 'hidden');
}

function openAddMoiModal(eventName) {
    $('#moi-event-name').text(eventName);
    $('#moi-modal').addClass('show');
    $('body').css('overflow', 'hidden');
}



async function editUser(userId){
    $("#edit-user-modal").html(ModelHtml.editUserModal);

    try {
        let user = await getUser(userId);


        let fields = $('#edit-user-modal').find('input[key], select[key], textarea[key]');
        fields.each(function () {
            let key = $(this).attr('key');
            if(key == "role"){
                $(this).val(user["role_formatted"]);
            }else{
                $(this).val(user[key]);
            }
        });
        $("#edit-user-save").on("click", function() {
            editUserData(user["user_id"]);
        });
        show("edit-user-modal");
    } catch (err) {
        console.error("Error fetching user:", err);
    }
}

function getUser(userId) {
    return new Promise((resolve, reject) => {
        makeApiCall(
            "/api/users/" + userId,
            Constants.HTTP_METHODS.GET,
            undefined,
            function (response) {
                if (response.code == 200) {
                    resolve(response.user);
                } else {
                    reject(response);
                }
            }
        );
    });
}


function editUserData(userId){
    let user = {};
    let fields = $('#edit-user-modal').find('input, select, #item_name');
	if(fields != undefined){
        for(let i=0; i<fields.length; i++){
            let key = $(fields[i]).attr('key');
            let value = $(fields[i]).val();
            user[key] = value;
        }
    }

    makeApiCall("/api/users/" + userId, Constants.HTTP_METHODS.PUT, JSON.stringify(user), function(response){
        if(response.code == 200){
            closeModal('edit-user-modal');
            updateUserRow(response.user)
        }
    })
}

function updateUserRow(user){
    let userrow = $("#user_row_" + user.user_id);
    userrow.find('[key="name"]').text(user.name);
    userrow.find('[key="role-badge"]').html(
        `<span class="badge ${user.role_formatted}">${user.role_formatted}</span>`
    );
    userrow.find('[key="email"]').text(user.email);
    userrow.find('[key="phone"]').text(user.phone);
}


function deleteUser(userId){
    makeApiCall("/api/users/" + userId, Constants.HTTP_METHODS.DELETE, undefined, function(response){
        if(response.code == 200){
            alert("user has been deleted");
            $("#user_row_" + userId).remove();
        }
    })
}