#!/bin/bash

set -euo pipefail

BASE_URL="${BASE_URL:-https://atlasop.cern.ch/elisa/api}"
TOKEN_FILE="${TOKEN_FILE:-token.txt}"
OUT_DIR="${OUT_DIR:-elisa-download}"
LIMIT="${LIMIT:-100}"
LOGBOOK="${LOGBOOK:-}"

usage() {
  cat <<'EOF'
Usage: download-elisa-messages.sh [options]

Downloads the latest ELisA messages as individual JSON files and fetches
attachments into per-message directories.

Options:
  -t, --token-file PATH   Path to token JSON file from auth-get-user-token
                          Default: token.txt
  -o, --out-dir PATH      Output directory
                          Default: elisa-download
  -l, --limit N           Number of latest messages to fetch
                          Default: 100
  -b, --base-url URL      ELisA API base URL
                          Default: https://atlasop.cern.ch/elisa/api
  -g, --logbook NAME      Optional logbook name segment
                          Example: ATLAS, TEST
  -h, --help              Show this help

Environment overrides:
  BASE_URL, TOKEN_FILE, OUT_DIR, LIMIT, LOGBOOK
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    -t|--token-file)
      TOKEN_FILE="$2"
      shift 2
      ;;
    -o|--out-dir)
      OUT_DIR="$2"
      shift 2
      ;;
    -l|--limit)
      LIMIT="$2"
      shift 2
      ;;
    -b|--base-url)
      BASE_URL="$2"
      shift 2
      ;;
    -g|--logbook)
      LOGBOOK="$2"
      shift 2
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      printf 'Unknown argument: %s\n\n' "$1" >&2
      usage >&2
      exit 1
      ;;
  esac
done

if ! command -v curl >/dev/null 2>&1; then
  printf 'Missing required command: curl\n' >&2
  exit 1
fi

if ! command -v jq >/dev/null 2>&1; then
  printf 'Missing required command: jq\n' >&2
  exit 1
fi

if [[ ! -f "$TOKEN_FILE" ]]; then
  printf 'Token file not found: %s\n' "$TOKEN_FILE" >&2
  exit 1
fi

TOKEN=$(jq -r '.access_token // empty' < "$TOKEN_FILE")
if [[ -z "$TOKEN" ]]; then
  printf 'Could not read .access_token from %s\n' "$TOKEN_FILE" >&2
  exit 1
fi

mkdir -p "$OUT_DIR/messages" "$OUT_DIR/attachments"

MESSAGES_URL="$BASE_URL/messages?limit=$LIMIT"
if [[ -n "$LOGBOOK" ]]; then
  MESSAGES_URL="$BASE_URL/$LOGBOOK/messages?limit=$LIMIT"
fi

printf 'Fetching latest %s messages from %s\n' "$LIMIT" "$MESSAGES_URL"

curl --fail --silent --show-error \
  --oauth2-bearer "$TOKEN" \
  -H 'Accept: application/json' \
  "$MESSAGES_URL" \
  -o "$OUT_DIR/messages-index.json"

MESSAGE_COUNT=$(jq '.message | length' "$OUT_DIR/messages-index.json")
printf 'Found %s messages\n' "$MESSAGE_COUNT"

jq -r '.message[].id' "$OUT_DIR/messages-index.json" | while read -r id; do
  message_dir="$OUT_DIR/attachments/$id"
  message_json="$OUT_DIR/messages/message-$id.json"
  attachments_json="$OUT_DIR/messages/message-$id-attachments.json"

  mkdir -p "$message_dir"

  if [[ -n "$LOGBOOK" ]]; then
    message_url="$BASE_URL/$LOGBOOK/messages/$id"
    attachments_url="$BASE_URL/$LOGBOOK/messages/$id/attachments"
  else
    message_url="$BASE_URL/messages/$id"
    attachments_url="$BASE_URL/messages/$id/attachments"
  fi

  printf 'Downloading message %s\n' "$id"
  curl --fail --silent --show-error \
    --oauth2-bearer "$TOKEN" \
    -H 'Accept: application/json' \
    "$message_url" \
    -o "$message_json"

  curl --fail --silent --show-error \
    --oauth2-bearer "$TOKEN" \
    -H 'Accept: application/json' \
    "$attachments_url" \
    -o "$attachments_json"

  attachment_count=$(jq '.attachments.count // 0' "$attachments_json")
  if [[ "$attachment_count" == "0" ]]; then
    continue
  fi

  jq -r '.attachments.attachment[] | [.id, .filename] | @tsv' "$attachments_json" | \
    while IFS=$'\t' read -r attachment_id filename; do
      safe_filename=$(printf '%s' "$filename" | tr '/' '_')
      if [[ -n "$LOGBOOK" ]]; then
        attachment_url="$BASE_URL/$LOGBOOK/messages/$id/attachments/$attachment_id"
      else
        attachment_url="$BASE_URL/messages/$id/attachments/$attachment_id"
      fi

      printf '  Downloading attachment %s for message %s\n' "$safe_filename" "$id"
      curl --fail --silent --show-error \
        --oauth2-bearer "$TOKEN" \
        "$attachment_url" \
        -o "$message_dir/$safe_filename"
    done
done

printf 'Download complete. Files are under %s\n' "$OUT_DIR"
