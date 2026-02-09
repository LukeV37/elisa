# ELiSA REST API's Documentation

Base URL: `https://your.host:8090/elisa/api`

This document describes the REST endpoints implemented in `APIRestController` and provides JSON and XML examples.

## Conventions

- Most endpoints accept an optional `{logbookName}` segment: `/api/{logbookName}/...`.
- If omitted, the default logbook is `ATLAS`.
- Content negotiation is handled via the `Accept` header or URL extensions (e.g., `.json`, `.xml`).
- Error responses are produced by the REST exception handler in a structured XML/JSON format.

## Authentication

Most `/api/**` endpoints require a user with role `USER`. The following auth methods are supported:

- HTTP Basic auth (LDAP users or the configured internal user).
- OAuth2/OIDC JWT bearer tokens (resource server validates CERN OIDC tokens).
- SSO header-based auth (`X-forwarded-login`) when deployed behind the appropriate proxy.

There are several options to authenticate with the REST API:
- for servers with **LDAP authentication** (for example in P1) use HTTP Basic auth with user credentials. (For ATLAS specific service, one can use a proxy from GPN.)  
```
curl -u user:pass -H 'Accept: application/json' http://elisagpn.cern.ch/elisa/api/messages/222
``` 
- for **interactive usage**, use OAuth2/OIDC token, acquired using CERN tools like auth-get-user-token
````
auth-get-user-token -c pc-atd-elisa-2 -o token.txt
curl --oauth2-bearer $(jq -r .access_token < token.txt) https://pc-atd-elisa-2.cern.ch/elisa/api/TEST/messages/140
````
- for **automated scripts** use a clientID application created in CERN Application Portal (https://application-portal.web.cern.ch/)
```
API_TOKEN=$(curl --location --request POST "https://auth.cern.ch/auth/realms/cern/api-access/token" --header 'Content-Type: application/x-www-form-urlencoded' --data-urlencode 'grant_type=client_credentials' --data-urlencode "client_id=YourClientID" --data-urlencode "client_secret=xxxx" --data-urlencode "audience=pc-atd-elisa-2" | jq -r '.access_token')
curl -X GET -H "Accept: */*" -H "Authorization: Bearer $API_TOKEN" https://pc-atd-elisa-2.cern.ch/elisa/api/TEST/messages/140 
```
- as an alternative, **for automated scripts**, a service account can be used to access the API (no 2FA authentication factor is needed). In this case, an sso cookie can be acquired using CERN tool auth-get-sso-cookie
```
auth-get-sso-cookie -u https://pc-atd-elisa-2.cern.ch -o ssocookie
curl -X GET  -H 'Content-Type: application/json' -H 'Accept: application/json' -i -b ssocookie https://pc-atd-elisa-2.cern.ch/elisa/api/TEST/messages/140
````

## Index
### Messages operations
- [Get a single message](#get-a-single-message)
- [Get a message thread](#get-a-message-thread)
- [Get a list of messages (pagination)](#get-a-list-of-messages-pagination)
- [Search for messages](#search-for-messages)
- [Get message body only](#get-message-body-only)
- [Update message body](#update-message-body)
- [Update message date](#update-message-date)
- [Update message status](#update-message-status)
- [Create a new message](#create-a-new-message)
- [Create a new message with attachments](#create-a-new-message-with-attachments)
- [Reply to a message](#reply-to-a-message)
- [Reply with attachments](#reply-with-attachments)
- [List attachments for a message](#list-attachments-for-a-message)
- [Download a specific attachment](#download-a-specific-attachment)
- [Upload attachments to an existing message](#upload-attachments-to-an-existing-message)
### Message configuration operations
- [List message types](#list-message-types)
- [List systems affected](#list-systems-affected)
- [Get systems affected for a message type](#get-systems-affected-for-a-message-type)
- [List option metadata for a message type](#list-option-metadata-for-a-message-type)
- [Get option metadata details](#get-option-metadata-details)
- [Get option metadata by value](#get-option-metadata-by-value)
### General
- [Check API health](#check-api-health)
- [Check and change the debug level](#check-and-change-the-debug-level)

### Get a single message

- `GET /api/messages/{messageID}`
- `GET /api/{logbookName}/messages/{messageID}`
  - Fetch a single message by ID.

Response JSON example:
```
{
  "id": 12345,
  "author": "Jane Doe",
  "username": "jdoe",
  "subject": "DAQ status",
  "date": "2024-02-01T12:00:00.000+0000",
  "body": "Short message body...",
  "message_type": "Run Control",
  "systems_affected": {
    "system_affected": ["DAQ", "Run Control"]
  },
  "status": "open",
  "logbook": 1,
  "encoding": 3,
  "has_attachments": 0,
  "has_replies": 0,
  "reply_to": 0,
  "thread_head": 12345,
  "host_ip": "192.0.2.10",
  "attachments": {
    "count": 0,
    "attachment": []
  },
  "options": {
    "count": 0,
    "option": []
  },
  "changedBy": null
}
```

Response XML example:
```
<message>
  <author>Jane Doe</author>
  <username>jdoe</username>
  <subject>DAQ status</subject>
  <date>2024-02-01T12:00:00.000+0000</date>
  <body>Short message body...</body>
  <message_type>Run Control</message_type>
  <systems_affected>
    <system_affected>DAQ</system_affected>
    <system_affected>Run Control</system_affected>
  </systems_affected>
  <id>12345</id>
  <logbook>1</logbook>
  <encoding>3</encoding>
  <has_attachments>0</has_attachments>
  <has_replies>0</has_replies>
  <reply_to>0</reply_to>
  <thread_head>12345</thread_head>
  <valid>valid</valid>
  <status>open</status>
  <host_ip>192.0.2.10</host_ip>
  <attachments>
    <count>0</count>
  </attachments>
  <options>
    <count>0</count>
  </options>
</message>
```

Example (JSON response):
```
curl -u <user>:<pass> -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345
```

Example (XML response):
```
curl -u <user>:<pass> -H "Accept: application/xml" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345
```

### Get a message thread

- `GET /api/threads/{messageID}`
- `GET /api/{logbookName}/threads/{messageID}`
  - Fetch the full thread for the message ID.

Response JSON example:
```
{
  "count": 2,
  "prev": null,
  "next": null,
  "message": [
    { "id": 100, "subject": "First" },
    { "id": 101, "subject": "Second" }
  ]
}
```

Response XML example:
```
<messages>
  <count>2</count>
  <message>
    <id>100</id>
    <subject>First</subject>
  </message>
  <message>
    <id>101</id>
    <subject>Second</subject>
  </message>
</messages>
```

Example (JSON response):
```
curl -u <user>:<pass> -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/threads/12345
```

Example (XML response):
```
curl -u <user>:<pass> -H "Accept: application/xml" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/threads/12345
```

### Get a list of messages (pagination)

- `GET /api/messages`
- `GET /api/{logbookName}/messages`
  - Fetch messages with optional pagination.

Response JSON example:
```
{
  "count": 2,
  "prev": "https://pc-atd-elisa-2.cern.ch/elisa/api/messages?page=1",
  "next": "https://pc-atd-elisa-2.cern.ch/elisa/api/messages?page=3",
  "message": [
    { "id": 100, "subject": "First" },
    { "id": 101, "subject": "Second" }
  ]
}
```

Response XML example:
```
<messages>
  <count>2</count>
  <prev>https://pc-atd-elisa-2.cern.ch/elisa/api/messages?page=1</prev>
  <next>https://pc-atd-elisa-2.cern.ch/elisa/api/messages?page=3</next>
  <message>
    <id>100</id>
    <subject>First</subject>
  </message>
  <message>
    <id>101</id>
    <subject>Second</subject>
  </message>
</messages>
```

Query parameters:
- `limit` (int)
- `page` (int)

Example:
```
curl -G -u <user>:<pass> -H "Accept: application/json" \
  --data-urlencode "limit=50" \
  --data-urlencode "page=2" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages
```

### Search for messages

- `GET /api/messages`
- `GET /api/{logbookName}/messages`
  - Search using query parameters.

Filters:
- `username` (string)
- `author` (string)
- `systems_affected` (comma-separated)
- `message_type` (string)
- `from` (string date)
- `to` (string date)
- `subject` (string, SQL LIKE)
- `month_interval` (int, default `3`)
- `text` (string, SQL LIKE)
- `runNumber` (string)

Response JSON example:
```
{
  "count": 1,
  "prev": null,
  "next": null,
  "message": [
    { "id": 12345, "subject": "DAQ start" }
  ]
}
```

Response XML example:
```
<messages>
  <count>1</count>
  <message>
    <id>12345</id>
    <subject>DAQ start</subject>
  </message>
</messages>
```

Example:
```
curl -G -u <user>:<pass> -H "Accept: application/json" \
  --data-urlencode "message_type=Run Control" \
  --data-urlencode "systems_affected=DAQ" \
  --data-urlencode "text=shift" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages
```

### Get message body only

- `GET /api/messages/{messageID}/body`
- `GET /api/{logbookName}/messages/{messageID}/body`
  - Returns only the message body.

Response JSON example:
```
{ "body": "Short message body..." }
```

Response XML example:
```
<message_body>
  <body>Short message body...</body>
</message_body>
```

Example:
```
curl -u <user>:<pass> -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/body
```

### Update message body

- `PUT /api/messages/{messageID}/body`
- `PUT /api/{logbookName}/messages/{messageID}/body`
  - Updates the message body.

Request JSON example:
```
{ "body": "Updated body text." }
```

Request XML example:
```
<message_body>
  <body>Updated body text.</body>
</message_body>
```

Example (JSON request):
```
curl -X PUT -u <user>:<pass> -H "Content-Type: application/json" -H "Accept: application/json" \
  -d '{"body":"Updated body text."}' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/body
```

Example (XML request):
```
curl -X PUT -u <user>:<pass> -H "Content-Type: application/xml" -H "Accept: application/xml" \
  -d '<message_body><body>Updated body text.</body></message_body>' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/body
```

### Update message date

- `PUT /api/messages/{messageID}/date`
- `PUT /api/{logbookName}/messages/{messageID}/date`
  - Updates the message date. Body is a plain string date.

Example:
```
curl -X PUT -u <user>:<pass> -H "Content-Type: text/plain" -H "Accept: application/json" \
  -d '01-02-2024 12:00:00' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/date
```

### Update message status

- `PUT /api/messages/{messageID}/status`
- `PUT /api/{logbookName}/messages/{messageID}/status`
  - Updates the message status. Body is a plain string.

Example:
```
curl -X PUT -u <user>:<pass> -H "Content-Type: text/plain" -H "Accept: application/json" \
  -d 'closed' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/status
```

### Create a new message

- `POST /api/messages`
- `POST /api/{logbookName}/messages`
  - Create a new message from JSON/XML.

Request JSON example:
```
{
  "subject": "DAQ start",
  "author": "Jane Doe",
  "body": "Shift started, all green.",
  "status": "open",
  "message_type": "Run Control",
  "systems_affected": {
    "system_affected": ["DAQ", "Run Control"]
  },
  "options": {
    "option": [
      { "name": "runNumber", "value": "123456" }
    ]
  }
}
```

Request XML example:
```
<input_message>
  <subject>DAQ start</subject>
  <author>Jane Doe</author>
  <body>Shift started, all green.</body>
  <status>open</status>
  <message_type>Run Control</message_type>
  <systems_affected>
    <system_affected>DAQ</system_affected>
    <system_affected>Run Control</system_affected>
  </systems_affected>
  <options>
    <option>
      <name>runNumber</name>
      <value>123456</value>
    </option>
  </options>
</input_message>
```

Example (JSON request):
```
curl -X POST -u <user>:<pass> -H "Content-Type: application/json" -H "Accept: application/json" \
  -d '{
    "subject": "DAQ start",
    "author": "Jane Doe",
    "body": "Shift started, all green.",
    "status": "open",
    "message_type": "Run Control",
    "systems_affected": {"system_affected": ["DAQ", "Run Control"]}
  }' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages
```

Example (XML request):
```
curl -X POST -u <user>:<pass> -H "Content-Type: application/xml" -H "Accept: application/xml" \
  -d '<input_message><subject>DAQ start</subject><author>Jane Doe</author><body>Shift started, all green.</body><status>open</status><message_type>Run Control</message_type><systems_affected><system_affected>DAQ</system_affected><system_affected>Run Control</system_affected></systems_affected></input_message>' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages
```

### Create a new message with attachments

- `POST /api/messages` (multipart)
- `POST /api/{logbookName}/messages` (multipart)
  - Parts: `message` (JSON/XML), plus file parts.

Example (JSON message part):
```
curl -X POST -u <user>:<pass> -H "Accept: application/json" \
  -F 'message={"subject":"DAQ start","author":"Jane Doe","body":"Shift started.","status":"open","message_type":"Run Control","systems_affected":{"system_affected":["DAQ"]}};type=application/json' \
  -F 'file=@/path/to/report.pdf' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages
```

Example (XML message part):
```
curl -X POST -u <user>:<pass> -H "Accept: application/xml" \
  -F 'message=<input_message><subject>DAQ start</subject><author>Jane Doe</author><body>Shift started.</body><status>open</status><message_type>Run Control</message_type><systems_affected><system_affected>DAQ</system_affected></systems_affected></input_message>;type=application/xml' \
  -F 'file=@/path/to/report.pdf' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages
```

### Reply to a message

- `POST /api/messages/{replyToMessageID}`
- `POST /api/{logbookName}/messages/{replyToMessageID}`
  - Create a reply to a message.

Request JSON example:
```
{
  "body": "Acknowledged.",
  "message_type": "Run Control",
  "subject": "RE: DAQ start",
  "systems_affected": {"system_affected": ["DAQ"]}
}
```

Request XML example:
```
<input_message>
  <body>Acknowledged.</body>
  <message_type>Run Control</message_type>
  <subject>RE: DAQ start</subject>
  <systems_affected>
    <system_affected>DAQ</system_affected>
  </systems_affected>
</input_message>
```

Example (JSON request):
```
curl -X POST -u <user>:<pass> -H "Content-Type: application/json" -H "Accept: application/json" \
  -d '{"body":"Acknowledged.","message_type":"Run Control","subject":"RE: DAQ start","systems_affected":{"system_affected":["DAQ"]}}' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345
```

Example (XML request):
```
curl -X POST -u <user>:<pass> -H "Content-Type: application/xml" -H "Accept: application/xml" \
  -d '<input_message><body>Acknowledged.</body><message_type>Run Control</message_type><subject>RE: DAQ start</subject><systems_affected><system_affected>DAQ</system_affected></systems_affected></input_message>' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345
```

### Reply with attachments

- `POST /api/messages/{replyToMessageID}` (multipart)
- `POST /api/{logbookName}/messages/{replyToMessageID}` (multipart)
  - Parts: `message` + files.

Example (JSON message part):
```
curl -X POST -u <user>:<pass> -H "Accept: application/json" \
  -F 'message={"body":"Log attached.","message_type":"Run Control","subject":"RE: DAQ start","systems_affected":{"system_affected":["DAQ"]}};type=application/json' \
  -F 'file=@/path/to/log.txt' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345
```

Example (XML message part):
```
curl -X POST -u <user>:<pass> -H "Accept: application/xml" \
  -F 'message=<input_message><body>Log attached.</body><message_type>Run Control</message_type><subject>RE: DAQ start</subject><systems_affected><system_affected>DAQ</system_affected></systems_affected></input_message>;type=application/xml' \
  -F 'file=@/path/to/log.txt' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345
```

### List attachments for a message

- `GET /api/messages/{messageID}/attachments`
- `GET /api/{logbookName}/messages/{messageID}/attachments`
  - List attachments.

Response JSON example:
```
{
  "attachments": {
    "count": 1,
    "attachment": [
      {
        "filename": "report.pdf",
        "link": "https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/attachments/77"
      }
    ]
  },
  "message_id": 12345
}
```

Response XML example:
```
<attachments>
  <count>1</count>
  <attachment>
    <filename>report.pdf</filename>
    <link>https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/attachments/77</link>
  </attachment>
</attachments>
```

Example (JSON response):
```
curl -u <user>:<pass> -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/attachments
```

Example (XML response):
```
curl -u <user>:<pass> -H "Accept: application/xml" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/attachments
```

### Download a specific attachment

- `GET /api/messages/{messageID}/attachments/{attachmentID}`
- `GET /api/{logbookName}/messages/{messageID}/attachments/{attachmentID}`
  - Download an attachment. Response `Content-Type` is inferred via Apache Tika.

Example:
```
curl -u <user>:<pass> -OJ \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/attachments/77
```

### Upload attachments to an existing message

- `POST /api/messages/{messageID}/attachments`
- `POST /api/{logbookName}/messages/{messageID}/attachments`
  - Upload one or more attachments.

Example:
```
curl -X POST -u <user>:<pass> -H "Accept: application/json" \
  -F 'file=@/path/to/image.png' \
  https://pc-atd-elisa-2.cern.ch/elisa/api/messages/12345/attachments
```

### List message types

- `GET /api/mt`
- `GET /api/{logbookName}/mt`
  - List message types.

Response JSON example:
```
{
  "count": 2,
  "message_type": ["Run Control", "DAQ"]
}
```

Response XML example:
```
<message_types>
  <count>2</count>
  <message_type>Run Control</message_type>
  <message_type>DAQ</message_type>
</message_types>
```

Example:
```
curl -H "Accept: application/json" https://pc-atd-elisa-2.cern.ch/elisa/api/mt
```

### List systems affected

- `GET /api/sa`
- `GET /api/{logbookName}/sa`
  - List systems affected.

Response JSON example:
```
{
  "count": 2,
  "system_affected": ["DAQ", "Run Control"]
}
```

Response XML example:
```
<systems_affected>
  <count>2</count>
  <system_affected>DAQ</system_affected>
  <system_affected>Run Control</system_affected>
</systems_affected>
```

Example:
```
curl -H "Accept: application/json" https://pc-atd-elisa-2.cern.ch/elisa/api/sa
```

### Get systems affected for a message type

- `GET /api/mt/{messageType}/sa`
- `GET /api/{logbookName}/mt/{messageType}/sa`

Response JSON example:
```
{
  "count": 1,
  "system_affected": ["DAQ"]
}
```

Response XML example:
```
<systems_affected>
  <count>1</count>
  <system_affected>DAQ</system_affected>
</systems_affected>
```

Example:
```
curl -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/mt/Run%20Control/sa
```

### List option metadata for a message type

- `GET /api/mt/{messageType}/opt`

Response JSON example:
```
{
  "count": 1,
  "option": [
    {
      "name": "runNumber",
      "possible_values": null,
      "type": "SINGLEVALUE",
      "comment": "Choose one among the possible values"
    }
  ]
}
```

Response XML example:
```
<options_metadata>
  <count>1</count>
  <option>
    <name>runNumber</name>
    <possible_values></possible_values>
    <type>SINGLEVALUE</type>
    <comment>Choose one among the possible values</comment>
  </option>
</options_metadata>
```

Example:
```
curl -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/mt/Run%20Control/opt
```

### Get option metadata details

- `GET /api/mt/{messageType}/opt/{optionName}`

Response JSON example:
```
{
  "name": "runNumber",
  "possible_values": "12345,12346",
  "type": "SINGLEVALUE",
  "comment": "Choose one among the possible values"
}
```

Response XML example:
```
<option_metadata>
  <name>runNumber</name>
  <possible_values>12345,12346</possible_values>
  <type>SINGLEVALUE</type>
  <comment>Choose one among the possible values</comment>
</option_metadata>
```

Example:
```
curl -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/mt/Run%20Control/opt/runNumber
```

### Get option metadata by value

- `GET /api/mt/{messageType}/opt/{optionName}/{value}`

Response JSON example:
```
{
  "count": 1,
  "option": [
    {
      "name": "subOption",
      "possible_values": "A,B",
      "type": "SINGLEVALUE",
      "comment": "Choose one among the possible values"
    }
  ]
}
```

Response XML example:
```
<options_metadata>
  <count>1</count>
  <option>
    <name>subOption</name>
    <possible_values>A,B</possible_values>
    <type>SINGLEVALUE</type>
    <comment>Choose one among the possible values</comment>
  </option>
</options_metadata>
```

Example:
```
curl -H "Accept: application/json" \
  https://pc-atd-elisa-2.cern.ch/elisa/api/mt/Run%20Control/opt/runNumber/12345
```

### Check API health

- `GET /api/`
  - Returns the welcome view name.

Example:
```
curl -sS https://pc-atd-elisa-2.cern.ch/elisa/api/
```

### Check and change the debug level

- `GET /actuator/loggers/atlas.tdaq.elisa`
  - returns the current debug level
- `POST /actuator/loggers/atlas.tdaq.elisa`
  - change the debug level to TRACE `-d '{"configuredLevel": "TRACE"}'`

Example:
````
curl -X GET -H 'Content-Type: application/json' -H 'Accept: application/json' -b ssocookie https://pc-atd-elisa-2.cern.ch/elisa/actuator/loggers/atlas.tdaq.elisa
curl -X POST -H 'Content-Type: application/json' -H 'Accept: application/json' -d '{"configuredLevel": "TRACE"}' -b ssocookie https://pc-atd-elisa-2.cern.ch/elisa/actuator/loggers/atlas.tdaq.elisa  
````