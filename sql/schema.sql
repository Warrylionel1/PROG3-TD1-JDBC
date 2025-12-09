create table product (
    id serial primary key,
    name varchar not null,
    price numeric(10, 2) not null check ( price > 0 ),
    creation_datetime timestamp not null default now()
);

create table product_category (
    id serial primary key,
    name varchar not null,
    product_id int not null,
    foreign key (product_id) references product(id)
);