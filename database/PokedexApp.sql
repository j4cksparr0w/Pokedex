CREATE DATABASE PokedexDB;
GO

USE PokedexDB;
GO




CREATE TABLE Users (
    ID INT IDENTITY(1,1) PRIMARY KEY,
    Username NVARCHAR(50) NOT NULL UNIQUE,
    PasswordHash NVARCHAR(255) NOT NULL,
    Role NVARCHAR(20) NOT NULL, -- 'ADMIN' ili 'USER'
    CreatedAt DATETIME DEFAULT GETDATE()
);


CREATE TABLE Types (
    ID INT IDENTITY(1,1) PRIMARY KEY,
    TypeName NVARCHAR(30) NOT NULL UNIQUE
);


CREATE TABLE Weaknesses (
    ID INT IDENTITY(1,1) PRIMARY KEY,
    WeaknessName NVARCHAR(30) NOT NULL UNIQUE
);


CREATE TABLE Abilities (
    ID INT IDENTITY(1,1) PRIMARY KEY,
    AbilityName NVARCHAR(50) NOT NULL UNIQUE
);


CREATE TABLE Pokemons (
    ID INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(50) NOT NULL,
    Category NVARCHAR(50) NOT NULL,
    IsLegendary BIT NOT NULL,
    ImagePath NVARCHAR(255) NULL
);


CREATE TABLE PokemonTypes (
    PokemonID INT NOT NULL,
    TypeID INT NOT NULL,
    PRIMARY KEY (PokemonID, TypeID),
    FOREIGN KEY (PokemonID) REFERENCES Pokemons(ID) ON DELETE CASCADE,
    FOREIGN KEY (TypeID) REFERENCES Types(ID) ON DELETE CASCADE
);


CREATE TABLE PokemonWeaknesses (
    PokemonID INT NOT NULL,
    WeaknessID INT NOT NULL,
    PRIMARY KEY (PokemonID, WeaknessID),
    FOREIGN KEY (PokemonID) REFERENCES Pokemons(ID) ON DELETE CASCADE,
    FOREIGN KEY (WeaknessID) REFERENCES Weaknesses(ID) ON DELETE CASCADE
);


CREATE TABLE PokemonAbilities (
    PokemonID INT NOT NULL,
    AbilityID INT NOT NULL,
    PRIMARY KEY (PokemonID, AbilityID),
    FOREIGN KEY (PokemonID) REFERENCES Pokemons(ID) ON DELETE CASCADE,
    FOREIGN KEY (AbilityID) REFERENCES Abilities(ID) ON DELETE CASCADE
);


CREATE TABLE RSSFeeds (
    ID INT IDENTITY(1,1) PRIMARY KEY,
    Title NVARCHAR(100),
    Description NVARCHAR(255),
    Link NVARCHAR(255),
    PubDate DATETIME
);



INSERT INTO Types (TypeName) VALUES
('Fire'), ('Water'), ('Grass'), ('Electric'), ('Flying'), ('Ice'), ('Rock'), ('Dragon'), ('Psychic'), ('Fighting'), ('Poison'), ('Ground'), ('Bug')
, ('Ghost'), ('Steel'), ('Dark'), ('Fairy');


INSERT INTO Weaknesses (WeaknessName) VALUES
('Fire'), ('Water'), ('Grass'), ('Electric'), ('Flying'), ('Ice'), ('Rock'), ('Dragon'), ('Psychic'), ('Fighting'), ('Poison'), ('Ground'), ('Bug')
, ('Ghost'), ('Steel'), ('Dark'), ('Fairy');

INSERT INTO Abilities (AbilityName) VALUES
('Overgrow'), ('Blaze'), ('Torrent'), ('Shield Dust'), ('Intimidate');




CREATE FUNCTION dbo.SplitString
(
    @List NVARCHAR(MAX),
    @Delimiter NVARCHAR(10)
)
RETURNS TABLE
AS
RETURN
(
    SELECT value AS Item
    FROM STRING_SPLIT(@List, @Delimiter)
    WHERE RTRIM(LTRIM(value)) <> ''
);
GO


CREATE PROCEDURE InsertPokemon
    @Name NVARCHAR(50),
    @Category NVARCHAR(50),
    @IsLegendary BIT,
    @ImagePath NVARCHAR(255),
    @TypeIDs NVARCHAR(MAX),      -- CSV: "1,2"
    @WeaknessIDs NVARCHAR(MAX),  -- CSV: "1,4"
    @AbilityIDs NVARCHAR(MAX)    -- CSV: "1,3"
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO Pokemons (Name, Category, IsLegendary, ImagePath)
    VALUES (@Name, @Category, @IsLegendary, @ImagePath);

    DECLARE @PokemonID INT = SCOPE_IDENTITY();

 
    IF (@TypeIDs IS NOT NULL AND LEN(@TypeIDs) > 0)
    BEGIN
        INSERT INTO PokemonTypes (PokemonID, TypeID)
        SELECT @PokemonID, TRY_CAST(Item AS INT) FROM dbo.SplitString(@TypeIDs, ',');
    END

  
    IF (@WeaknessIDs IS NOT NULL AND LEN(@WeaknessIDs) > 0)
    BEGIN
        INSERT INTO PokemonWeaknesses (PokemonID, WeaknessID)
        SELECT @PokemonID, TRY_CAST(Item AS INT) FROM dbo.SplitString(@WeaknessIDs, ',');
    END

    IF (@AbilityIDs IS NOT NULL AND LEN(@AbilityIDs) > 0)
    BEGIN
        INSERT INTO PokemonAbilities (PokemonID, AbilityID)
        SELECT @PokemonID, TRY_CAST(Item AS INT) FROM dbo.SplitString(@AbilityIDs, ',');
    END
END
GO



CREATE PROCEDURE GetAllPokemons
AS
BEGIN
    SELECT * FROM Pokemons;
END
GO



CREATE PROCEDURE DeletePokemon
    @PokemonID INT
AS
BEGIN
    DELETE FROM Pokemons WHERE ID = @PokemonID;
END
GO




CREATE PROCEDURE RegisterUser
    @Username NVARCHAR(50),
    @PasswordHash NVARCHAR(255),
    @Role NVARCHAR(20)
AS
BEGIN
    INSERT INTO Users (Username, PasswordHash, Role)
    VALUES (@Username, @PasswordHash, @Role);
END
GO



CREATE PROCEDURE GetUserByUsername
    @Username NVARCHAR(50)
AS
BEGIN
    SELECT * FROM Users WHERE Username = @Username;
END
GO





----------------------------------------------------------------------


CREATE PROCEDURE DeleteAllData
AS
BEGIN
    DELETE FROM PokemonTypes;
    DELETE FROM PokemonWeaknesses;
    DELETE FROM PokemonAbilities;
    DELETE FROM Pokemons;
    DELETE FROM Types;
    DELETE FROM Weaknesses;
    DELETE FROM Abilities;
 
    DELETE FROM Users WHERE Role = 'USER';
    DELETE FROM RSSFeeds;
END
GO



---------------------------------------------------------------------

---------------------- RSS FEEDS ------------------------------------


CREATE PROCEDURE InsertRSSFeed
    @Title NVARCHAR(100),
    @Description NVARCHAR(255),
    @Link NVARCHAR(255),
    @PubDate DATETIME
AS
BEGIN
    INSERT INTO RSSFeeds (Title, Description, Link, PubDate)
    VALUES (@Title, @Description, @Link, @PubDate);
END
GO

CREATE PROCEDURE GetAllRSSFeeds
AS
BEGIN
    SELECT * FROM RSSFeeds;
END
GO








INSERT INTO Users (Username, PasswordHash, Role) ---  password: admin123
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN');






IF COL_LENGTH('dbo.RSSFeeds', 'ImageUrl') IS NULL
    ALTER TABLE dbo.RSSFeeds ADD ImageUrl NVARCHAR(255) NULL;
IF COL_LENGTH('dbo.RSSFeeds', 'LocalImagePath') IS NULL
    ALTER TABLE dbo.RSSFeeds ADD LocalImagePath NVARCHAR(255) NULL;

GO


IF OBJECT_ID('dbo.InsertRSSFeed', 'P') IS NOT NULL
    DROP PROCEDURE dbo.InsertRSSFeed;
GO
CREATE PROCEDURE dbo.InsertRSSFeed
    @Title NVARCHAR(255),
    @Link  NVARCHAR(500),
    @PubDate DATETIME2,
    @ImageUrl NVARCHAR(255) = NULL,
    @LocalImagePath NVARCHAR(255) = NULL
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO dbo.RSSFeeds(Title, Link, PubDate, ImageUrl, LocalImagePath)
    VALUES (@Title, @Link, @PubDate, @ImageUrl, @LocalImagePath);
END
GO


IF OBJECT_ID('dbo.GetAllRSSFeeds', 'P') IS NOT NULL
    DROP PROCEDURE dbo.GetAllRSSFeeds;
GO
CREATE PROCEDURE dbo.GetAllRSSFeeds
AS
BEGIN
    SET NOCOUNT ON;
    SELECT ID, Title, Link, PubDate, ImageUrl, LocalImagePath
    FROM dbo.RSSFeeds
    ORDER BY PubDate DESC;
END
GO
