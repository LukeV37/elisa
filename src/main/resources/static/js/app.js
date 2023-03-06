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
    $("#notifs").html("");
}

function wsconnect() {
    var socket = new SockJS('/elisa/display');
   stompClient = Stomp.over(socket);
    stompClient.connect({}, function (frame) {
        setConnected(true);
        //console.log('Connected: ' + frame);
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
}

/*function sendName() {
    stompClient.send("/app/hello", {}, JSON.stringify({'name': $("#name").val()}));
}*/

function showNotification(message) {
    $("#notifs").html(""); $("#notifs").append("<span class=\"notificationspan\">" + message + "</span>");
}