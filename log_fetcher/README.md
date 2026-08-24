# Log Fetcher

Authenticate and create `token.txt`:

```bash
auth-get-user-token -c atlasop -o token.txt
```

Download the latest 100 messages plus attachments:

```bash
bash download-elisa-messages.sh
```

Useful options:

```bash
bash download-elisa-messages.sh -l 20
bash download-elisa-messages.sh -o my-logs
bash download-elisa-messages.sh -g ATLAS
```
