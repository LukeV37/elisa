var stompClient = null;

function setConnected(connected) {
    //$("#connect").prop("disabled", connected);
    //$("#disconnect").prop("disabled", !connected);
    if (connected) {
        $("#conversation").show();
    }
    else {
        $("#conversation").hide();
    }
    $("#greetings").html("");
}

function wsconnect() {
    //var socket = new SockJS('/elisa/welcome');
    var socket = new SockJS('/elisa/display');
   stompClient = Stomp.over(socket);
    stompClient.connect({}, function (frame) {
        setConnected(true);
        console.log('Connected: ' + frame);
        stompClient.subscribe('/topic/notifications', function (greeting) {
            showNotification(JSON.parse(greeting.body).content);
        });
    });
}

function wsdisconnect() {
    if (stompClient !== null) {
        stompClient.disconnect();
    }
    setConnected(false);
    console.log("Disconnected");
}

/*function sendName() {
    stompClient.send("/app/hello", {}, JSON.stringify({'name': $("#name").val()}));
}*/

function showNotification(message) {
    if($("#greetings").text()==="New entry available!") {
        $("#greetings").html("");
        $("#greetings").append("<span class=\"badge badge-info ml-4\">" + "New entries available!" + "</span>");
    }
    else if($("#greetings").text()==="") {
        $("#greetings").append("<span class=\"badge badge-info ml-4\">" + message + "</span>");
    }
}