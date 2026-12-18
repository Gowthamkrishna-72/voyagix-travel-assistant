create table if not exists users(
	user_id bigint auto_increment primary key,
	username varchar(64) unique not null,
	password_hash varchar(255) not null,
	full_name varchar(128),
	email varchar(128),
	phone_encrypted varchar(255),
	address_encrypted varchar(255),
	role varchar(32) not null,
	clearance varchar(32) not null,
	enabled boolean not null default true,
	created_at timestamp default current_timestamp
);
create table if not exists destinations(
	destination_id bigint auto_increment primary key,
	name varchar(128) not null,
	state varchar(64),
	country varchar(64),
	region varchar(32),
	description text,
	average_budget decimal(10,2),
	best_season varchar(64),
	has_beaches boolean default false
);
create table if not exists hotels(
	hotel_id bigint auto_increment primary key,
	destination_id bigint not null,
	name varchar(128) not null,
	price_per_night decimal(10,2) not null,
	star_rating int,
	user_rating decimal(3,1),
	swimming_pool boolean default false,
	wifi boolean default false,
	breakfast boolean default false,
	room_capacity int not null default 2,
	index idx_hotels_destination (destination_id),
	index idx_hotels_price (price_per_night),
	constraint foreign_key_hotel_destination foreign key(destination_id) references destinations(destination_id)
);
create table if not exists activities(
	activity_id bigint auto_increment primary key,
	destination_id bigint not null,
	name varchar(128) not null,
	category varchar(64),
	price decimal(10,2),
	duration_hours int,
	index idx_activities_destination (destination_id),
	constraint foreign_key_activity_destination foreign key(destination_id) references destinations(destination_id)
);
create table if not exists flights(
    flight_id bigint auto_increment primary key,
    destination_id bigint not null,
    airline varchar(64),
    departure_city varchar(64),
    price decimal(10,2),
    departure_time datetime,
    index idx_flights_destination (destination_id),
    constraint foreign_key_flight_destination foreign key(destination_id) references destinations(destination_id)
);
create table if not exists bookings(
    booking_id bigint auto_increment primary key,
    user_id bigint not null,
    destination_id bigint not null,
    hotel_id bigint not null,
    check_in date not null,
    check_out date not null,
    guests int not null default 1,
    rooms int not null default 1,
    hotel_subtotal decimal(10,2),
    total_amount decimal(10,2),
    status varchar(32) default 'CONFIRMED',
    created_at timestamp default current_timestamp,
    index idx_bookings_user (user_id),
    constraint foreign_key_booking_user foreign key(user_id) references users(user_id),
    constraint foreign_key_booking_destination foreign key(destination_id) references destinations(destination_id),
    constraint foreign_key_booking_hotel foreign key(hotel_id) references hotels(hotel_id) 
);
create table if not exists activity_bookings(
	activity_booking_id bigint auto_increment primary key,
	booking_id bigint null,
	user_id bigint not null,
	activity_id bigint not null,
	activity_date date not null,
	quantity int default 1,
	total_amount decimal(10,2),
	status varchar(32) default 'CONFIRMED',
	created_at timestamp default current_timestamp,
	constraint foreign_key_activity_bookings_bookings foreign key(booking_id) references bookings(booking_id),
	constraint foreign_key_activity_bookings_users foreign key(user_id) references users(user_id),
	constraint foreign_key_activity_bookings_activity foreign key(activity_id) references activities(activity_id)
);
create table if not exists flight_bookings(
	flight_booking_id bigint auto_increment primary key,
	booking_id bigint null,
    user_id bigint not null,
    flight_id bigint not null,
    departure_date date,
    passengers int default 1,
    total_amount decimal(10,2),
    status varchar(32) default 'CONFIRMED',
    created_at timestamp default current_timestamp,
    constraint foreign_key_flight_bookings_bookings foreign key(booking_id) references bookings(booking_id),
    constraint foreign_key_flight_bookings_user foreign key(user_id) references users(user_id),
    constraint foreign_key_flight_bookings_flight foreign key(flight_id) references flights(flight_id)
);
create table if not exists payments(
    payment_id bigint auto_increment primary key,
    booking_id bigint null,
    flight_booking_id bigint null,
    activity_booking_id bigint null,
    amount decimal(10,2),
    method varchar(32),
    reference_type varchar(16),
    card_last_four_digits_encrypted varchar(255),
    status varchar(32),
    paid_at timestamp default current_timestamp,
    constraint foreign_key_payment_booking foreign key(booking_id) references bookings(booking_id),
    constraint foreign_key_payment_flight_booking foreign key(flight_booking_id) references flight_bookings(flight_booking_id),
    constraint foreign_key_payment_activity_booking foreign key(activity_booking_id) references activity_bookings(activity_booking_id),
    constraint check_payment_reference check(
		(
		(case when booking_id is not null then 1 else 0 end)+
		(case when flight_booking_id is not null then 1 else 0 end)+
		(case when activity_booking_id is not null then 1 else 0 end)
		)=1
	),
	constraint check_payment_type check(
		reference_type in ('HOTEL','COMBO','FLIGHT','ACTIVITY')
	)
); 