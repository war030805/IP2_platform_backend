insert into users(id, bio, displayname, email, username)
values(
        '12db7349-9995-46e8-8ddb-32f692e7000c',
       'Just a test user :D',
       'TestUser67',
       'user@example.com',
       'TestUser'
      );

insert into games(id, name, description,image,genre,status,price,rating)
values (
        '12db2244-9995-46e8-8ddb-32f692e7777c',
           'Elden Quest',
        'Build castles make friends, fight enemies!',
        'https://www.historyhit.com/app/uploads/2021/10/Stronghold-750px.jpg',
        'STRATEGY',
        'AVAILABLE',
        '39.99',
        '4'
       );

insert into games(id, name, description,image,genre,status,price, reduced_price,rating)
values (
           '15ac7349-9995-46e8-8ddb-32f692e6666c',
           'Star Arena',
           'Protect forts make friends, fight zombies!',
           'https://cdn.oneesports.gg/cdn-data/2023/06/Leagueo…nds_SoulFighter_Event_Arena_GameMode-1024x576.jpg',
           'SCIFI',
           'AVAILABLE',
           '24.99',
        '21',
        '3'
       )