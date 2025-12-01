
window.onload = function() {
    loadLanguage("en");
}

function loadLanguage(langCode) {
    makeApiCall(Constants.LANGUAGE_FILE_PATH[langCode], Constants.HTTP_METHODS.GET, undefined, function(response) {
        console.log(response);
        if (response) {
            console.log(response)
            $('[data-i18n]').each(function() {
                const key = $(this).data(Constants.I18N);
                if (response[key]) {
                    $(this).text(response[key]);
                }
            });
        } else {
            console.log('Failed to change language');
        }
    });
}

function changeLanguage(langCode) {
    loadLanguage(langCode);
}

function openLoginForm(){
    $("#overlay").show();
    $("#login-form-container").show();
    $("#login-form").append(ModelHtml.loginModalHtml);
    $("#login-form").show();
    $("body").css("overflow", "hidden");
}


function hideLoginModal(){
    $("#login-form").empty();
    $("#overlay").hide();
    $("#login-form-container").hide();
    $("#login-form").hide();
    $("#login-form").empty();
    $("body").css("overflow", "auto");
}

function togglePassword() {
    const $field = $('#signin-password');
    const $button = $field.siblings('.password-toggle');
    
    if ($field.attr('type') === 'password') {
        $field.attr('type', 'text');
        $button.html('🙈');
    } else {
        $field.attr('type', 'password');
        $button.html('👁️');
    }
}

function login(){
    let data = {}
    data.email = $("#credential-container #signin-email").val();
    data.password = $("#credential-container #signin-password").val();
    makeApiCall("/api/auth/login", Constants.HTTP_METHODS.POST, JSON.stringify(data), function(response) {
        console.log(response);
        if (response) {
            $("body").html(response);
        } else {
            console.log('Failed to login');
        }
    });
}