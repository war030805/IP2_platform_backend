insert into users(id, bio, displayname, email, username)
values(
        '12db7349-9995-46e8-8ddb-32f692e7000c',
       'Just a test user :D',
       'TestUser67',
       'user@example.com',
       'TestUser'
      );

insert into games(id, name, description,image,status,price,rating)
values (
           '12db2244-9995-46e8-8ddb-32f692e7777c',
           'Elden Quest',
           'Build castles make friends, fight enemies!',
           'https://www.historyhit.com/app/uploads/2021/10/Stronghold-750px.jpg',
           'AVAILABLE',
           39.99,
           4
       );

insert into game_genres(game_id, genre) values ('12db2244-9995-46e8-8ddb-32f692e7777c', 'STRATEGY');
insert into game_genres(game_id, genre) values ('12db2244-9995-46e8-8ddb-32f692e7777c', 'RPG');

insert into games(id, name, description,image,status,price, reduced_price,rating)
values (
           '15ac7349-9995-46e8-8ddb-32f692e6666c',
           'Star Arena',
           'Protect forts make friends, fight zombies!',
           'https://assetsio.gnwcdn.com/fort-board-game-layout.jpg?width=690&quality=85&format=jpg&dpr=1.5&auto=webp',
           'AVAILABLE',
           '24.99',
        '21',
        '3'
       );

insert into game_genres(game_id, genre) values ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'SCIFI');
insert into game_genres(game_id, genre) values ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'STRATEGY');