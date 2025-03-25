#!/bin/bash

LAST_VERSION="${VERSION}"
LAST_RELEASE="${RELEASE}"
CURRENT_VERSION=$(rpm -q --qf '%{VERSION}\n' elisa)

#if [ -f "$LAST_VERSION_FILE" ]; then
#  LAST_VERSION=$(cat "$LAST_VERSION_FILE")
#else
#  LAST_VERSION=""
#fi
SENDER=$(whoami)
if [ "$CURRENT_VERSION" != "$LAST_VERSION" ]; then
  sed -i "s/Environment=VERSION=$PARTITION_COLUMN.*/Environment=VERSION=${CURRENT_VERSION}/" /var/local/elisa/elisa.service
  TO="alina.radu@cern.ch"
  HOSTNAME=$(hostname)
  SUBJECT="[ELisA] RPM ${VERSION}-${RELEASE} installed on ${HOSTNAME}"
  if [[ $HOSTNAME =~ "cern.ch" ]]; then
    echo -e "Subject:$SUBJECT" | mail -r "$SENDER@cern.ch" -t "$TO"
  else
    echo -e "Subject:$SUBJECT" | mail -t "$TO"
  fi
fi
