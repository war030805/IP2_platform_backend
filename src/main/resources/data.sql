insert into users(id, bio,level, displayname, email, username, status, last_seen)
values(
          '12db7349-9995-46e8-8ddb-32f692e7000c',
          'Just a test user :D',
       1,
          'TestUser67',
          'user@example.com',
          'TestUser',
       'OFFLINE',
       '0001-01-01 00:00:00'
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

insert into games(id, name, description,image,status,price,rating)
values (
           '13db2244-9995-46e8-8ddb-32f692e7777c',
           'Cyber Legends',
           'Survive in the most futuristic city',
           'https://eu-images.contentstack.com/v3/assets/bltabaa95ef14172c61/blt04906700859246e0/672b24c1a6e7a862c7fba77d/future-ready-cities-promo.jpg?width=1280&auto=webp&quality=80&format=jpg&disable=upscale',
           'AVAILABLE',
           45.99,
           5
       );
insert into game_genres(game_id, genre) values ('13db2244-9995-46e8-8ddb-32f692e7777c', 'ACTION');
insert into game_genres(game_id, genre) values ('13db2244-9995-46e8-8ddb-32f692e7777c', 'RPG');
insert into owned_games(id, user_id, game_id, hours_played)values ('13db2244-9995-46e8-8ddb-42f692e7777c', '12db7349-9995-46e8-8ddb-32f692e7000c', '13db2244-9995-46e8-8ddb-32f692e7777c', 0);

insert into games(id, name, description,image,status,price,rating)
values (
           '23aa1111-0001-46e8-8ddb-32f692e70001',
           'Mystic Quest',
           'Explore a mystical world full of secrets',
           'https://images.stockcake.com/public/b/e/9/be9d8e2c-8ed5-42f7-851e-a12211e56529_large/enchanted-forest-scene-stockcake.jpg',
           'AVAILABLE',
           45.99,
           4.5
       );
insert into game_genres(game_id, genre) values ('23aa1111-0001-46e8-8ddb-32f692e70001', 'ADVENTURE');

insert into owned_games(id, user_id, game_id, hours_played)
values ('33bb2222-0001-46e8-8ddb-32f692e70001', '12db7349-9995-46e8-8ddb-32f692e7000c','23aa1111-0001-46e8-8ddb-32f692e70001', 30);


insert into games(id, name, description,image,status,price,rating)
values (
           '23aa1111-0002-46e8-8ddb-32f692e70002',
           'Racing Rivals',
           'Compete in high-speed neon street races',
           'https://c4.wallpaperflare.com/wallpaper/193/556/883/car-neon-chevrolet-corvette-race-cars-hd-wallpaper-preview.jpg',
           'AVAILABLE',
           45.99,
           4.2
       );
insert into game_genres(game_id, genre) values ('23aa1111-0002-46e8-8ddb-32f692e70002', 'RACING');

insert into owned_games(id, user_id, game_id, hours_played)
values ('33bb2222-0002-46e8-8ddb-32f692e70002', '12db7349-9995-46e8-8ddb-32f692e7000c','23aa1111-0002-46e8-8ddb-32f692e70002', 18);


insert into games(id, name, description,image,status,price,rating)
values (
           '23aa1111-0003-46e8-8ddb-32f692e70003',
           'Battle Arena',
           'Fight your way to the top in intense arena battles',
           'https://t3.ftcdn.net/jpg/05/88/22/84/360_F_588228457_koKzaFeEinbH01aFSQeS4NjPdHnebgVY.jpg',
           'AVAILABLE',
           45.99,
           4.9
       );
insert into game_genres(game_id, genre) values ('23aa1111-0003-46e8-8ddb-32f692e70003', 'FIGHTING');

insert into owned_games(id, user_id, game_id, hours_played)
values ('33bb2222-0003-46e8-8ddb-32f692e70003', '12db7349-9995-46e8-8ddb-32f692e7000c','23aa1111-0003-46e8-8ddb-32f692e70003', 55);


insert into games(id, name, description,image,status,price,rating)
values (
           '23aa1111-0004-46e8-8ddb-32f692e70004',
           'Space Odyssey',
           'Embark on an interstellar role-playing adventure',
           'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSzBFidf0FuY7p9H9cOzYdn2LjMEF0LnudEhw&s',
           'AVAILABLE',
           45.99,
           4.6
       );
insert into game_genres(game_id, genre) values ('23aa1111-0004-46e8-8ddb-32f692e70004', 'SCIFI');
insert into game_genres(game_id, genre) values ('23aa1111-0004-46e8-8ddb-32f692e70004', 'RPG');

insert into owned_games(id, user_id, game_id, hours_played)
values ('33bb2222-0004-46e8-8ddb-32f692e70004', '12db7349-9995-46e8-8ddb-32f692e7000c','23aa1111-0004-46e8-8ddb-32f692e70004', 37);

insert into games(id, name, description,image,status,price,rating)
values (
           '23aa1111-0005-46e8-8ddb-32f692e70005',
           'Puzzle Master',
           'Challenge your mind with complex puzzles',
           'https://images5.alphacoders.com/372/372113.jpg',
           'AVAILABLE',
           45.99,
           4.3
       );
insert into game_genres(game_id, genre) values ('23aa1111-0005-46e8-8ddb-32f692e70005', 'PUZZLE');

insert into owned_games(id, user_id, game_id, hours_played)
values ('33bb2222-0005-46e8-8ddb-32f692e70005', '12db7349-9995-46e8-8ddb-32f692e7000c','23aa1111-0005-46e8-8ddb-32f692e70005', 12);


INSERT INTO users (id, bio,level, displayname, email, username, status, last_seen)
VALUES ('a8befecd-694e-4748-b00c-a80fbf7b909e', 'bio',3,'testUser1','warre@hotmail.com','testUser1','OFFLINE','0001-01-01 00:00:00'),
       ('a8207180-13fa-410e-8def-8583f394e5bf','bio',2,'testUser2','warre@hotmail.com','testUser2','OFFLINE','0001-01-01 00:00:00');

INSERT INTO games (price, rating, reduced_price, id, description, image, name, status, url_to_game)
VALUES (
        '10',
        5,
        0,
        '508f2de4-4743-42b2-9a31-e2d259d0856b',
        'tic tac toe',
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTJd6tIrqyz0C3Quc9ohvlqK6DhvTXO2gJKQA&s',
        'tic tac toe',
        'AVAILABLE',
        'http://localhost:8081/api/games/create'
       );

INSERT INTO owned_games (hours_played, game_id, id, user_id)
VALUES (0,
        '508f2de4-4743-42b2-9a31-e2d259d0856b',
        '346a0b4d-4381-4cae-9384-ed7dbaf62fea',
        'a8befecd-694e-4748-b00c-a80fbf7b909e'),
    (0,
     '508f2de4-4743-42b2-9a31-e2d259d0856b',
     '59e23c86-781e-4209-ab0e-738734d550bb',
     'a8207180-13fa-410e-8def-8583f394e5bf'
     );

INSERT INTO lobbies (game_id, host, id, player_two, status)
VALUES ('508f2de4-4743-42b2-9a31-e2d259d0856b',
        'a8befecd-694e-4748-b00c-a80fbf7b909e',
        '27269471-3dd7-4447-8bf3-9c9a41f53d48',
        'a8207180-13fa-410e-8def-8583f394e5bf',
        'PLAYING'
        );


INSERT INTO achievements (max_progress, points, game_id, id, description, name)
VALUES (100,10,'12db2244-9995-46e8-8ddb-32f692e7777c',
    'ae409bdc-c1b3-4172-8fc5-b44a85d73c63', 'des','loop'),
    (30, 10, '12db2244-9995-46e8-8ddb-32f692e7777c',
     'a35941f4-3e66-46a3-8c83-cbe95e5adb8f','des2', 'sprint');

INSERT INTO owned_games (hours_played, game_id, id, user_id)
VALUES (0, '12db2244-9995-46e8-8ddb-32f692e7777c','3049cbba-f251-4c46-aff4-9ae9cdf46fe5',
        'a8befecd-694e-4748-b00c-a80fbf7b909e');

INSERT INTO user_achievements (current_progress, max_progress, achievement_id, user_id)
VALUES (50, 100, 'ae409bdc-c1b3-4172-8fc5-b44a85d73c63',
        'a8befecd-694e-4748-b00c-a80fbf7b909e'),
    (17, 30, 'a35941f4-3e66-46a3-8c83-cbe95e5adb8f',
     'a8befecd-694e-4748-b00c-a80fbf7b909e');

insert into friendships (id, user_a_id, user_b_id, created_at)
values ('a8befecd-694e-4748-b00c-32f692e7000c','a8befecd-694e-4748-b00c-a80fbf7b909e','12db7349-9995-46e8-8ddb-32f692e7000c', '2-12-2025 22:01');

insert into friend_requests(id, sender, receiver, created_at)
values ('a8befecd-694e-4748-b00c-32f692e7000c','a8207180-13fa-410e-8def-8583f394e5bf','12db7349-9995-46e8-8ddb-32f692e7000c', '2-12-2025 22:01');
