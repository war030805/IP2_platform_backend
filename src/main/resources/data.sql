INSERT INTO users(id, bio, level, displayname, email, username, status, last_seen)
VALUES
    ('28f7519b-5ab7-4848-b971-2b5a66b3273f', 'Just a test user :D', 1, 'TestUser67',
     'user@example.com', 'TestUser', 'OFFLINE', '0001-01-01 00:00:00'),

    ('a8befecd-694e-4748-b00c-a80fbf7b909e', 'bio', 3, 'testUser1',
     'warre@hotmail.com', 'testUser1', 'OFFLINE', '0001-01-01 00:00:00'),

    ('a8207180-13fa-410e-8def-8583f394e5bf', 'bio', 2, 'testUser2',
     'test@hotmail.com', 'testUser2', 'OFFLINE', '0001-01-01 00:00:00'),

    ('12db7349-9995-46e8-8ddb-32f692e7000c', 'bio', 5, 'testUser3',
     'test@hotmail.com', 'testUser3', 'OFFLINE', '0001-01-01 00:00:00'),
    ('ccbef6bf-6139-4f8a-94ab-fdc73b029888', 'bio', 5, 'janeDoe',
     'janedoe@hotmail.com', 'janeDoe', 'OFFLINE', '0001-01-01 00:00:00');

INSERT INTO games(id, name, description, image, status, price, rating, max_players, min_players)
VALUES
    ('12db2244-9995-46e8-8ddb-32f692e7777c', 'Elden Quest',
     'Build castles make friends, fight enemies!',
     'https://www.historyhit.com/app/uploads/2021/10/Stronghold-750px.jpg',
     'AVAILABLE', 39.99, 4, 10, 5),

    ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'Star Arena',
     'Protect forts make friends, fight zombies!',
     'https://assetsio.gnwcdn.com/fort-board-game-layout.jpg?width=690&quality=85&format=jpg&dpr=1.5&auto=webp',
     'AVAILABLE', 24.99, 3, 10, 5),

    ('13db2244-9995-46e8-8ddb-32f692e7777c', 'Cyber Legends',
     'Survive in the most futuristic city',
     'https://eu-images.contentstack.com/v3/assets/bltabaa95ef14172c61/blt04906700859246e0/672b24c1a6e7a862c7fba77d/future-ready-cities-promo.jpg',
     'AVAILABLE', 45.99, 5, 10, 5),

    ('23aa1111-0001-46e8-8ddb-32f692e70001', 'Mystic Quest',
     'Explore a mystical world full of secrets',
     'https://images.stockcake.com/public/b/e/9/be9d8e2c-8ed5-42f7-851e-a12211e56529_large/enchanted-forest-scene-stockcake.jpg',
     'AVAILABLE', 45.99, 4.5, 10, 5),

    ('23aa1111-0002-46e8-8ddb-32f692e70002', 'Racing Rivals',
     'Compete in high-speed neon street races',
     'https://c4.wallpaperflare.com/wallpaper/193/556/883/car-neon-chevrolet-corvette-race-cars-hd-wallpaper-preview.jpg',
     'AVAILABLE', 45.99, 4.2, 10, 5),

    ('23aa1111-0003-46e8-8ddb-32f692e70003', 'Battle Arena',
     'Fight your way to the top in intense arena battles',
     'https://t3.ftcdn.net/jpg/05/88/22/84/360_F_588228457_koKzaFeEinbH01aFSQeS4NjPdHnebgVY.jpg',
     'AVAILABLE', 45.99, 4.9, 10, 5),

    ('23aa1111-0004-46e8-8ddb-32f692e70004', 'Space Odyssey',
     'Embark on an interstellar role-playing adventure',
     'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSzBFidf0FuY7p9H9cOzYdn2LjMEF0LnudEhw&s',
     'AVAILABLE', 45.99, 4.6, 10, 5),

    ('23aa1111-0005-46e8-8ddb-32f692e70005', 'Puzzle Master',
     'Challenge your mind with complex puzzles',
     'https://images5.alphacoders.com/372/372113.jpg',
     'AVAILABLE', 45.99, 4.3, 10, 5);

INSERT INTO game_genres(game_id, genre) VALUES
                                            ('12db2244-9995-46e8-8ddb-32f692e7777c', 'STRATEGY'),
                                            ('12db2244-9995-46e8-8ddb-32f692e7777c', 'RPG'),

                                            ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'SCIFI'),
                                            ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'STRATEGY'),

                                            ('13db2244-9995-46e8-8ddb-32f692e7777c', 'ACTION'),
                                            ('13db2244-9995-46e8-8ddb-32f692e7777c', 'RPG'),

                                            ('23aa1111-0001-46e8-8ddb-32f692e70001', 'ADVENTURE'),
                                            ('23aa1111-0002-46e8-8ddb-32f692e70002', 'RACING'),
                                            ('23aa1111-0003-46e8-8ddb-32f692e70003', 'FIGHTING'),
                                            ('23aa1111-0004-46e8-8ddb-32f692e70004', 'SCIFI'),
                                            ('23aa1111-0004-46e8-8ddb-32f692e70004', 'RPG'),
                                            ('23aa1111-0005-46e8-8ddb-32f692e70005', 'PUZZLE');

INSERT INTO owned_games(user_id, game_id, hours_played) VALUES
                                                            ('28f7519b-5ab7-4848-b971-2b5a66b3273f', '13db2244-9995-46e8-8ddb-32f692e7777c', 0),
                                                            ('28f7519b-5ab7-4848-b971-2b5a66b3273f', '23aa1111-0001-46e8-8ddb-32f692e70001', 30),
                                                            ('28f7519b-5ab7-4848-b971-2b5a66b3273f', '23aa1111-0002-46e8-8ddb-32f692e70002', 18),
                                                            ('28f7519b-5ab7-4848-b971-2b5a66b3273f', '23aa1111-0003-46e8-8ddb-32f692e70003', 55),
                                                            ('28f7519b-5ab7-4848-b971-2b5a66b3273f', '23aa1111-0004-46e8-8ddb-32f692e70004', 37),
                                                            ('28f7519b-5ab7-4848-b971-2b5a66b3273f', '23aa1111-0005-46e8-8ddb-32f692e70005', 12),
                                                            ('12db7349-9995-46e8-8ddb-32f692e7000c', '12db2244-9995-46e8-8ddb-32f692e7777c', 0),
                                                            ('12db7349-9995-46e8-8ddb-32f692e7000c', '8496c496-a884-48ed-9bb3-7c3aa50fb8ca', 0),
                                                            ('ccbef6bf-6139-4f8a-94ab-fdc73b029888', '04a8b83f-776e-4d8e-9153-bc563b4d5098', 0);

INSERT INTO lobbies(id, game_id, host, status, max_players, min_players)
VALUES ('27269471-3dd7-4447-8bf3-9c9a41f53d48',
        '508f2de4-4743-42b2-9a31-e2d259d0856b',
        'a8befecd-694e-4748-b00c-a80fbf7b909e',
        'AWAITING_PLAYERS', 2, 2),
       ('a2211ce0-6a86-42af-8172-0451eaf39b81','12db2244-9995-46e8-8ddb-32f692e7777c',
        'a8befecd-694e-4748-b00c-a80fbf7b909e','AWAITING_PLAYERS',2,2),
       ('a2211ce0-6a86-42af-8172-0451eaf39b82','8496c496-a884-48ed-9bb3-7c3aa50fb8ca',
        '12db7349-9995-46e8-8ddb-32f692e7000c','AWAITING_PLAYERS',1,1);

INSERT INTO achievements (id, name, description, max_progress, points, type ,game_id)
VALUES
    ('ae409bdc-c1b3-4172-8fc5-b44a85d73c63', 'loop', 'des', 1, 10, 'DEFAULT',
     '12db2244-9995-46e8-8ddb-32f692e7777c'),

    ('a35941f4-3e66-46a3-8c83-cbe95e5adb8f', 'sprint', 'des2', 100, 10, 'DEFAULT',
     '12db2244-9995-46e8-8ddb-32f692e7777c');

INSERT INTO user_achievements (user_id, achievement_id, current_progress, unlocked_at)
VALUES
    ('12db7349-9995-46e8-8ddb-32f692e7000c', 'ae409bdc-c1b3-4172-8fc5-b44a85d73c63', 1,  '2025-12-01 10:00:00'),
    ('12db7349-9995-46e8-8ddb-32f692e7000c', 'a35941f4-3e66-46a3-8c83-cbe95e5adb8f', 50,  null);

INSERT INTO profile_visibilities (user_id, statistics, achievements, progress)
VALUES
    ('28f7519b-5ab7-4848-b971-2b5a66b3273f', 'PUBLIC', 'PRIVATE', 'PRIVATE'),
    ('a8befecd-694e-4748-b00c-a80fbf7b909e', 'PUBLIC', 'PUBLIC', 'PRIVATE'),
    ('a8207180-13fa-410e-8def-8583f394e5bf', 'PRIVATE', 'PUBLIC', 'PUBLIC');

INSERT INTO friendships (id, user_a_id, user_b_id, created_at)
VALUES ('a8befecd-694e-4748-b00c-32f692e7000c',
        'a8befecd-694e-4748-b00c-a80fbf7b909e',
        '28f7519b-5ab7-4848-b971-2b5a66b3273f',
        '2025-12-02 22:01:00');

INSERT INTO friend_requests (id, sender, receiver, created_at)
VALUES ('a8befecd-694e-4748-b00c-32f692e7000c',
        'a8207180-13fa-410e-8def-8583f394e5bf',
        '28f7519b-5ab7-4848-b971-2b5a66b3273f',
        '2025-12-02 22:01:00');
