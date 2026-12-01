set referential_integrity false;

truncate table idempotent_processing;
truncate table shedlock;
truncate table deferred_message;
truncate table legacy_data_synchronization_execution;
truncate table registration_change_log;
truncate table mark_frame_to_mark_registration;
truncate table mark_descriptor_to_mark_registration;
truncate table mark_frame;
truncate table mark_descriptor;
truncate table registration;
truncate table legacy_owner;

drop sequence if exists legacy_licence_registration_sequence;
create sequence legacy_licence_registration_sequence start with 10001;

drop sequence if exists registration_sequence;
create sequence registration_sequence start with 100001;

set referential_integrity true;


