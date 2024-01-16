%define __jar_repack 0
Name: elisa
Version: %{version}
Release: %{release}
Summary: ELisA logbook
License: ATLAS TDAQ
Group: Development/Tools
BuildArch: x86_64
BuildRoot: %(mktemp -ud %{_tmppath}/%{name}-%{version}-%{release}-XXXXXX)  

%description
ELisA with Spring Boot

%pre
getent group logbook >/dev/null || groupadd -r logbook
getent passwd logbook >/dev/null || \
    useradd -r -g logbook -m -d /home/logbook -s /sbin/nologin \
    -c "Service account to run ELisA logbook" logbook

%install
rm -rf $RPM_BUILD_ROOT
mkdir -p $RPM_BUILD_ROOT/var/local/elisa
rm -rf $RPM_BUILD_ROOT/var/local/elisa/src/main/webapp/WEB-INF/jsp/*
mkdir -p $RPM_BUILD_ROOT/var/local/elisa/src/main/webapp/WEB-INF/jsp
mkdir -p $RPM_BUILD_ROOT/var/local/elisa/db/mysql

cp -p %{_sourcedir}/target/elisa.jar $RPM_BUILD_ROOT/var/local/elisa/
cp -p %{_sourcedir}/src/main/webapp/WEB-INF/jsp/* $RPM_BUILD_ROOT/var/local/elisa/src/main/webapp/WEB-INF/jsp/
cp -p %{_sourcedir}/elisa.conf $RPM_BUILD_ROOT/var/local/elisa/
cp -p %{_sourcedir}/elisa.service $RPM_BUILD_ROOT/var/local/elisa/
sed -i "s/Environment=version=$PARTITION_COLUMN.*/Environment=version=%{version}/" $RPM_BUILD_ROOT/var/local/elisa/elisa.service
sed -i "s/Environment=release=$PARTITION_COLUMN.*/Environment=release=%{release}/" $RPM_BUILD_ROOT/var/local/elisa/elisa.service
cp -p %{_sourcedir}/db/mysql/* $RPM_BUILD_ROOT/var/local/elisa/db/mysql/

%post
#if [ -x "$(command -v mail)" ]; then
#  echo "ELisA RPM %{name}-%{version}-%{release} installed on $(hostname -f)" | mail -s "[ELisA] RPM %{name}-%{version}-%{release} installed on $(hostname -f)" alina.radu@cern.ch
#fi
#check if the same version is installed already
#if grep -q "%{version}" /etc/systemd/system/elisa.service; then
#  sed -i "s/Environment=samevrs=$PARTITION_COLUMN.*/Environment=samevrs=true/" $RPM_BUILD_ROOT/var/local/elisa/elisa.service
#else
#  sed -i "s/Environment=samevrs=$PARTITION_COLUMN.*/Environment=samevrs=false/" $RPM_BUILD_ROOT/var/local/elisa/elisa.service
#fi
#fix selinux context, else elisa is not started
semanage fcontext -a -t bin_t /var/local/elisa/elisa.jar
restorecon -irv /var/local/elisa/elisa.jar
##start elisa service
cp -p $RPM_BUILD_ROOT/var/local/elisa/elisa.service /etc/systemd/system/.
systemctl daemon-reload
systemctl restart elisa

%files
%attr(755,logbook,logbook) /var/local/elisa
%attr(644,logbook,logbook) /var/local/elisa/elisa.conf
%attr(644,logbook,logbook) /var/local/elisa/elisa.service
%config(noreplace) /var/local/elisa/elisa.conf
