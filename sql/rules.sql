-- stops a user from saving progress that is higher than the work's total units
CREATE OR REPLACE FUNCTION checkProgress() RETURNS TRIGGER AS $$
BEGIN
  IF NEW.currentProgress > (SELECT totalUnits FROM Media WHERE mediaID = NEW.mediaID FOR SHARE) THEN
    RAISE EXCEPTION 'Progress exceeds the total units of this work';
  END IF;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trgProgress 
BEFORE INSERT OR UPDATE ON Tracks 
FOR EACH ROW 
EXECUTE PROCEDURE checkProgress();



-- stops an admin from lowering a work's total units below progress a user has already recorded
CREATE OR REPLACE FUNCTION checkUnits() RETURNS TRIGGER AS $$
BEGIN
  IF EXISTS (SELECT 1 FROM Tracks WHERE mediaID = NEW.mediaID AND currentProgress > NEW.totalUnits) THEN
    RAISE EXCEPTION 'A user already has progress beyond that total';
  END IF;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trgUnits 
BEFORE UPDATE OF totalUnits ON Media 
FOR EACH ROW 
EXECUTE PROCEDURE checkUnits();



-- only lets a user follow a list that is public + belongs to someone else
CREATE OR REPLACE FUNCTION checkFollow() RETURNS TRIGGER AS $$
BEGIN
  IF EXISTS (SELECT 1 FROM mediaList WHERE listID = NEW.listID AND (NOT isPublic OR userID = NEW.userID)) THEN
    RAISE EXCEPTION 'You can only follow public lists owned by someone else';
  END IF;
  RETURN NEW;
END; 
$$ LANGUAGE plpgsql;

CREATE TRIGGER trgFollow 
BEFORE INSERT OR UPDATE ON Follows 
FOR EACH ROW 
EXECUTE PROCEDURE checkFollow();



-- updates the last updated date when a tracking entry changes,
-- marks it "Completed" when progress reaches the total units
CREATE OR REPLACE FUNCTION touchTracks() RETURNS trigger AS $$
BEGIN
  IF TG_OP = 'UPDATE' THEN
    NEW.lastUpdated := CURRENT_DATE;
  END IF;
  IF NEW.currentProgress > 0
     AND (TG_OP = 'INSERT' OR NEW.currentProgress IS DISTINCT FROM OLD.currentProgress)
     AND NEW.currentProgress >= (SELECT totalUnits FROM Media WHERE mediaID = NEW.mediaID) THEN
    NEW.status := 'Completed';
  END IF;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trgTouchTracks
BEFORE INSERT OR UPDATE ON Tracks
FOR EACH ROW 
EXECUTE PROCEDURE touchTracks();