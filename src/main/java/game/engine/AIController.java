package game.engine;

import game.collectibles.ArcaneBoost;
import game.collectibles.TimeWarp;
import game.dice.*;
import game.engine.enums.RealmColor;
import game.engine.enums.RewardStates;
import game.exceptions.BonusException;
import game.exceptions.InvalidMoveException;
import javafx.util.Pair;

import java.util.ArrayList;

import game.creatures.*;
import game.creatures.greenclasses.Gaia;

import java.util.Objects;

public class AIController {

    Player AI;
    int selectedDragon;
    int turnLossParam = -3;       //parameter 1 to be changed for when playing a move will make us lose 1 single move
    int timeWarpParam = 1;
    int arcaneBoostParam = 2;
    int elementalCrestParam = 3;

    public AIController() {
        AI = new Player();
    }

    public int averageRemainingTurns(int maxTurns, int currentTurn, int maxRounds, int currentRound) {
        return (int)((maxRounds - currentRound) * (maxTurns * 0.8) + (maxTurns - currentTurn));
        //          rounds      multiplied by     turns     plus    remaining turns now
        // the rounds calculation accounts for forgotten by adding 1, then subtracting 1 because we don't want to include the current round
        // So it ends up being maxRounds - currentRound + 1 - 1 == maxRounds - currentRound
        // multiplying maxTurns by 0.8 in order to try to get an average of the number of turns the AI will play
        // since the default is 3 I want the average to be 2.5 or so, so 3 * 0.8 = 2.4, which satisfies the condition (almost)
    }

    public void makeMove(Dice[] dice, int currentTurn, int maxTurns) {

        //for each dice, simulate its possible moves

    }

    //keep in mind that you might want to evaluate recursively the resultant dice



    //key represents dragonValue, value represents score value

    public Pair evaluateRed(RedDice redDice, int averageRemainingTurns, Player player, Dice[] dice, int remainingNumberOfTurns) {
        int value = redDice.getValue();
        Dragon dragon = ((Dragon)player.getScoreSheet().getCreatureByColor(RealmColor.RED));
        Dragon[] dragons = dragon.getDragons();
        Pair<Integer, Integer> pair = new Pair<>(-1, -1);
        for (int i = 0; i < 4; i++) {
            if (Objects.equals(dragons[i].getFace(), value) || Objects.equals(value, dragons[i].getWings()) || Objects.equals(dragons[i].getTail(), value) || Objects.equals(value, dragons[i].getHeart()))
            {
                if (pair.getKey().equals(-1))
                    pair = new Pair<>(i, -1);
                else
                    pair = new Pair<>(pair.getKey(), i);
            }
        }
        if (pair.getKey() == -1)
            return new Pair(-1, -1);

        Double[] magnitudes = {1/7.0, 2/7.0, 4/7.0};
        Double[] scores = {10.0, 14.0, 16.0, 20.0};


        //only one dragon can be attacked
        //check which move this is
        //first is of 1/7 magnitude
        //second is of 2/7 magnitude
        //third is of 4/7 magnitude

        double firstValue = helperRed(dragon, pair.getKey(), magnitudes, scores, value, averageRemainingTurns, player.clone(), dice, remainingNumberOfTurns);
        double secondValue = pair.getValue() == -1 ? -1 : helperRed(dragon, pair.getValue(), magnitudes, scores, value, averageRemainingTurns, player.clone(), dice, remainingNumberOfTurns);

        int selectedDragon;

        if (firstValue > secondValue)
            selectedDragon = pair.getKey();
        else
            selectedDragon = pair.getValue();
        return new Pair(selectedDragon, Math.max(firstValue, secondValue));
    }

    public double helperRed(Dragon dragon, int dragIndex, Double[] magnitudes, Double[] scores, int value, int averageRemainingTurns, Player player, Dice[] dice, int remainingNumberOfTurns) {
        Dragon[] dragons = dragon.getDragons();
        Dragon currentDragon = dragons[dragIndex];

        int whichMoveItIs = -1;

        if (Objects.equals(null, currentDragon.getFace()))
            whichMoveItIs++;

        if (Objects.equals(null, currentDragon.getWings()))
            whichMoveItIs++;

        if (Objects.equals(null, currentDragon.getTail()))
            whichMoveItIs++;

        if (Objects.equals(null, currentDragon.getHeart()))
            whichMoveItIs++;

        double multiplier = magnitudes[whichMoveItIs];
        double score = scores[dragIndex];

        double trueScore = score*multiplier;

        //0 -> face
        //1 -> wings
        //2 -> tail
        //3 -> heart

        int bodyPart;

        if (Objects.equals(currentDragon.getFace(), value))
            bodyPart = 0;
        else if (Objects.equals(currentDragon.getWings(), value))
            bodyPart = 1;
        else if (Objects.equals(currentDragon.getTail(), value))
            bodyPart = 2;
        else
            bodyPart = 3;

        int distance = -1;
        for (int i = 0; i < 4; i++) {
            if (bodyPart == 0) {
                distance += Objects.equals(null, dragons[i].getFace()) ? 0 : 1;
            }
            else if (bodyPart == 1) {
                distance += Objects.equals(null, dragons[i].getWings()) ? 0 : 1;
            }
            else if (bodyPart == 2) {
                distance += Objects.equals(null, dragons[i].getTail()) ? 0 : 1;
            }
            else {
                distance += Objects.equals(null, dragons[i].getHeart()) ? 0 : 1;
            }
        }
        int timeWarps = 0;
        int arcaneBoosts = 0;
        int elementalCrests = 0;

        for (TimeWarp timeWarp: player.getTimeWarps()) {
            if (timeWarp.getStatus().equals(RewardStates.ACQUIRED))
                timeWarps--;
        }

        for (ArcaneBoost arcaneBoost: player.getArcaneBoosts()) {
            if (arcaneBoost.getStatus().equals(RewardStates.ACQUIRED))
                arcaneBoosts--;
        }

        elementalCrests = -player.getScoreSheet().getElementalCrests();

        if (distance <= averageRemainingTurns) {
            //it is a bonus
            Dragon dragonSimulation;
            Player newPlayer = player.clone();
            dragonSimulation = ((Dragon) newPlayer.getScoreSheet().getCreatureByColor(RealmColor.RED));
            RedDice die = new RedDice(value, dragIndex+1);
            ArrayList<scoreDicePair> arrayList = new ArrayList<>();
            try {
                dragonSimulation.makeMove(die);
            } catch (BonusException e) {
                arrayList = evaluateBonus(e , averageRemainingTurns, newPlayer);
            }

            for (TimeWarp timeWarp: newPlayer.getTimeWarps()) {
                if (timeWarp.getStatus().equals(RewardStates.ACQUIRED))
                    timeWarps++;
            }

            for (ArcaneBoost arcaneBoost: newPlayer.getArcaneBoosts()) {
                if (arcaneBoost.getStatus().equals(RewardStates.ACQUIRED))
                    arcaneBoosts++;
            }

            elementalCrests += newPlayer.getScoreSheet().getElementalCrests();

            player = newPlayer;

            trueScore += timeWarps*0.67 + arcaneBoosts*1.2 + elementalCrests*2.0;

            if (arrayList.isEmpty())
                return trueScore;
            double score1 = 0;
            double score2 = 0;
            score1 = arrayList.get(0).getScore();
            if (arrayList.size() == 2)
                score2 = arrayList.get(1).getScore();
            trueScore += score1 + score2;
        }
        return trueScore;
    }


    class scoreDicePair{
        double score;
        Dice dice;

        public scoreDicePair(double score, Dice dice) {
            this.score = score;
            this.dice = dice;
        }

        public double getScore() {
            return score;
        }

        public Dice getDice() {
            return dice;
        }
    }
    public void fillUpDice(RealmColor realmColor, ArrayList<Dice> dice) {
        if (realmColor.equals(RealmColor.RED)) {
            for (int i = 1; i <= 6; i++)
                dice.add(new RedDice(i));
        }
        else if (realmColor.equals(RealmColor.GREEN)) {
            for (int i = 2; i <= 12; i++)
                dice.add(new GreenDice(i));
        }
        else if (realmColor.equals(RealmColor.BLUE)) {
            for (int i = 1; i <= 6; i++)
                dice.add(new BlueDice(i));
        }
        else if (realmColor.equals(RealmColor.MAGENTA)) {
            for (int i = 1; i <= 6; i++)
                dice.add(new MagentaDice(i));
        }
        else {
            for (int i = 1; i <= 6; i++)
                dice.add(new YellowDice(i));
        }
    }

    public ArrayList<scoreDicePair> evaluateBonus(BonusException bonusException, int averageRemainingTurns, Player player) {
        RealmColor realmColor1 = bonusException.getRealmColor1();
        RealmColor realmColor2 = bonusException.getRealmColor2();

        ArrayList<scoreDicePair> arrayListToBeReturned = new ArrayList<>();

        ArrayList<Dice> diceToBeEvaluated = new ArrayList<>();
        if (!realmColor1.equals(RealmColor.WHITE))
            fillUpDice(realmColor1, diceToBeEvaluated);
        else {
            fillUpDice(RealmColor.RED, diceToBeEvaluated);
            fillUpDice(RealmColor.GREEN, diceToBeEvaluated);
            fillUpDice(RealmColor.BLUE, diceToBeEvaluated);
            fillUpDice(RealmColor.MAGENTA, diceToBeEvaluated);
            fillUpDice(RealmColor.YELLOW, diceToBeEvaluated);
        }

        Player newPlayer = player.clone();

        double score = 0.0;
        Dice chosenBonus1 = new Dice();
        for (Dice dice: diceToBeEvaluated) {
            if (dice instanceof RedDice) {
                Player tempNewPlayer = player.clone();
                double tempScore = (double) evaluateRed((RedDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0).getValue();
                if (tempScore > score) {
                    score = tempScore;
                    chosenBonus1 = dice;
                    newPlayer = tempNewPlayer;
                }
            }
            else if (dice instanceof GreenDice) {
                Player tempNewPlayer = player.clone();
                double tempScore = evaluateGreen((GreenDice) dice,  averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                if (tempScore > score) {
                    score = tempScore;
                    chosenBonus1 = dice;
                    newPlayer = tempNewPlayer;
                }
            }
            else if (dice instanceof BlueDice) {
                Player tempNewPlayer = player.clone();
                double tempScore = evaluateBlue((BlueDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                if (tempScore > score) {
                    score = tempScore;
                    chosenBonus1 = dice;
                    newPlayer = tempNewPlayer;
                }
            }
            else if (dice instanceof MagentaDice) {
                Player tempNewPlayer = player.clone();
                double tempScore = evaluateMagenta((MagentaDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                if (tempScore > score) {
                    score = tempScore;
                    chosenBonus1 = dice;
                    newPlayer = tempNewPlayer;
                }
            }
            else {
                Player tempNewPlayer = player.clone();
                double tempScore = evaluateYellow((YellowDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                if (tempScore > score) {
                    score = tempScore;
                    chosenBonus1 = dice;
                    newPlayer = tempNewPlayer;
                }
            }
        }



        player = newPlayer;

        arrayListToBeReturned.add(new scoreDicePair(score, chosenBonus1));

        if (!realmColor2.equals(RealmColor.PARENT)) {

            diceToBeEvaluated = new ArrayList<>();

            if (!realmColor1.equals(RealmColor.WHITE))
                fillUpDice(realmColor1, diceToBeEvaluated);

            else {
                fillUpDice(RealmColor.RED, diceToBeEvaluated);
                fillUpDice(RealmColor.GREEN, diceToBeEvaluated);
                fillUpDice(RealmColor.BLUE, diceToBeEvaluated);
                fillUpDice(RealmColor.MAGENTA, diceToBeEvaluated);
                fillUpDice(RealmColor.YELLOW, diceToBeEvaluated);
            }

            Player newPlayer2 = player.clone();

            score = 0.0;
            Dice chosenBonus2 = new Dice();
            for (Dice dice: diceToBeEvaluated) {
                if (dice instanceof RedDice) {
                    Player tempNewPlayer = player.clone();
                    double tempScore = (double) evaluateRed((RedDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0).getValue();
                    if (tempScore > score) {
                        score = tempScore;
                        chosenBonus2 = dice;
                        newPlayer2 = tempNewPlayer;
                    }
                }
                else if (dice instanceof GreenDice) {
                    Player tempNewPlayer = player.clone();
                    double tempScore = evaluateGreen((GreenDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                    if (tempScore > score) {
                        score = tempScore;
                        chosenBonus2 = dice;
                        newPlayer2 = tempNewPlayer;
                    }
                }
                else if (dice instanceof BlueDice) {
                    Player tempNewPlayer = player.clone();
                    double tempScore = evaluateBlue((BlueDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                    if (tempScore > score) {
                        score = tempScore;
                        chosenBonus2 = dice;
                        newPlayer2 = tempNewPlayer;
                    }
                }
                else if (dice instanceof MagentaDice) {
                    Player tempNewPlayer = player.clone();
                    double tempScore = evaluateMagenta((MagentaDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                    if (tempScore > score) {
                        score = tempScore;
                        chosenBonus2 = dice;
                        newPlayer2 = tempNewPlayer;
                    }
                }
                else {
                    Player tempNewPlayer = player.clone();
                    double tempScore = evaluateYellow((YellowDice) dice, averageRemainingTurns, tempNewPlayer, new Dice[]{}, 0);
                    if (tempScore > score) {
                        score = tempScore;
                        chosenBonus2 = dice;
                        newPlayer2 = tempNewPlayer;
                    }
                }
            }
            player = newPlayer2;
            arrayListToBeReturned.add(new scoreDicePair(score, chosenBonus2));
        }
        return arrayListToBeReturned;
    }

    public double evaluateGreen(GreenDice greenDice, ArcanePrism whiteDie, int averageRemainingTurns, Player player, Dice[] dice, int remainingTurns) {

        int greenCounter = ((Gaia)(player.getScoreSheet().getCreatureByColor(RealmColor.GREEN))).getDeadGaurdians();

        ArrayList<scoreDicePair> res= new ArrayList<>();

        ArrayList<TimeWarp> timewarpsTemp= player.getTimeWarps();
        int timewarps=0;
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps--;
        }

        ArrayList<ArcaneBoost> arcaneBoosts = player.getArcaneBoosts();
        int arcaneBoostNum=0;
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum--;
        }        

        try{
            ((Gaia)(player.getScoreSheet().getCreatureByColor(RealmColor.GREEN))).makeMove(new GreenDice(greenDice.getValue()+whiteDie.getValue()));
        }catch (BonusException e ){
            res = evaluateBonus(e, averageRemainingTurns, player);
        }catch(InvalidMoveException e2){
        }

        
        timewarpsTemp= player.getTimeWarps();
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps++;
        }

        arcaneBoosts = player.getArcaneBoosts();
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum++;
        }

        double total = 0;
        for (scoreDicePair scoreDicePair : res) {
            total += scoreDicePair.getScore(); 
        }

        int counter = 0;
        for (Dice die: dice) {
            if (die.getValue() >= greenDice.getValue()  && die != greenDice)  counter++;
        }


        if (arcaneBoostNum > 0 )    {total += arcaneBoostParam;}  // handle getting an arcane boosts
        if (timewarps > 0)    {total += timeWarpParam;}  // handle getting a timewarp
        total -= counter - remainingTurns <0 ? Math.abs(counter-remainingTurns) * turnLossParam :0 ;

        int [] arr = {1,2,3,4,5,6,7,8,9,10,11};
        return total += arr[greenCounter];
    }

    public double evaluateBlue(BlueDice blueDice, int averageRemainingTurns, Player player, Dice[] dice, int remainingTurns) {
        int blueCounter =   ((Hydra)(player.getScoreSheet().getCreatureByColor(RealmColor.BLUE))).getHeadsKilled();


        ArrayList<TimeWarp> timewarpsTemp= player.getTimeWarps();
        int timewarps=0;
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps--;
        }

        ArrayList<ArcaneBoost> arcaneBoosts = player.getArcaneBoosts();
        int arcaneBoostNum=0;
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum--;
        }


        ArrayList<scoreDicePair> res= new ArrayList<>();
        try{
            ((Hydra)(player.getScoreSheet().getCreatureByColor(RealmColor.BLUE))).makeMove(blueDice);
        }
        catch(InvalidMoveException e){

        }catch(BonusException  e){
            res = evaluateBonus(e, averageRemainingTurns, player);
        }

        timewarpsTemp= player.getTimeWarps();
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps++;
        }

        arcaneBoosts = player.getArcaneBoosts();
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum++;
        }
      

        double total =0;
        for (scoreDicePair tempPair  : res) {
            total += tempPair.getScore();            
        }

        if (arcaneBoostNum > 0 )    {total += arcaneBoostParam;}  // handle getting an arcane boosts
        if (timewarps > 0)    {total += timeWarpParam;}  // handle getting a timewarp

        int counter = 0;
        for (Dice die: dice) {
            if (die.getValue() >= blueDice.getValue()  && die != blueDice)  counter++;
        }

        total -= counter - remainingTurns <0 ? Math.abs(counter-remainingTurns) * turnLossParam :0 ;

        double [] arr = {1,70/36,96/36,108/36,100/36,6,35/36,32/36,27/36,200/36,121/63};
        return total +  arr[blueCounter];
    }

    public double evaluateMagenta(MagentaDice magentaDice, int averageRemainingTurns, Player player, Dice[] dice, int remainingTurns) {
        ArrayList<TimeWarp> timewarpsTemp= player.getTimeWarps();
        int timewarps=0;
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps--;
        }

        ArrayList<ArcaneBoost> arcaneBoosts = player.getArcaneBoosts();
        int arcaneBoostNum=0;
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum--;
        }

        ArrayList<scoreDicePair> res= new ArrayList<>();

        try{
            ((Phoenix)(player.getScoreSheet().getCreatureByColor(RealmColor.MAGENTA))).makeMove(magentaDice);
        }catch( InvalidMoveException e){
            return 0;
        }catch (BonusException e2){
            res = evaluateBonus(e2, averageRemainingTurns, player);
        }

        timewarpsTemp= player.getTimeWarps();
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps++;
        }

        arcaneBoosts = player.getArcaneBoosts();
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum++;
        }
        
        double total =0;
        if (arcaneBoostNum > 0 )    {total += arcaneBoostParam;}  // handle getting an arcane boosts
        if (timewarps > 0)    {total += timeWarpParam;}  // handle getting a timewarp

        
        for (scoreDicePair tempPair  : res) {
            total += tempPair.getScore();            
        }

        int counter = 0;
        for (Dice die: dice) {
            if (die.getValue() >= magentaDice.getValue()  && die != magentaDice)  counter++;
        }

        total -= counter - remainingTurns <0 ? Math.abs(counter-remainingTurns) * turnLossParam :0 ;

        int x = magentaDice.getValue();
        return total+ 2.734*(x-(x*x*x)/36.0);

    }

    public double evaluateYellow(YellowDice yellowDice, int averageRemainingTurns, Player player, Dice[] dice, int remainingTurns) {

        int yellowCounter = ((Lion)(player.getScoreSheet().getCreatureByColor(RealmColor.YELLOW))).getDeadLions();

        ArrayList<TimeWarp> timewarpsTemp= player.getTimeWarps();
        int timewarps=0;
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps--;
        }

        ArrayList<ArcaneBoost> arcaneBoosts = player.getArcaneBoosts();
        int arcaneBoostNum=0;
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum--;
        }

        ArrayList<scoreDicePair> res= new ArrayList<>();
        try{
            ((Lion)(player.getScoreSheet().getCreatureByColor(RealmColor.YELLOW))).makeMove(yellowDice);
        }catch(BonusException e){
             res = evaluateBonus(e, averageRemainingTurns, player);
        }

        timewarpsTemp= player.getTimeWarps();
        for (TimeWarp temp : timewarpsTemp) {
            if (temp.getStatus() == RewardStates.ACQUIRED) timewarps++;
        }

        arcaneBoosts = player.getArcaneBoosts();
        for (ArcaneBoost temp : arcaneBoosts) {
            if (temp.getStatus() == RewardStates.ACQUIRED) arcaneBoostNum++;
        }


        double total =0;
        for (scoreDicePair tempPair  : res) {
            total += tempPair.getScore();            
        }

        int counter = 0;
        for (Dice die: dice) {
            if (die.getValue() >= yellowDice.getValue()  && die != yellowDice)  counter++;
        }

        if (arcaneBoostNum > 0 )    {total += arcaneBoostParam;}  // handle getting an arcane boosts
        if (timewarps > 0)    {total += timeWarpParam;}  // handle getting a timewarp

        total -= counter - remainingTurns <0 ? Math.abs(counter-remainingTurns) * turnLossParam :0 ;

        String temp = ((Lion)(player.getScoreSheet().getCreatureByColor(RealmColor.YELLOW))).getMultiplier(yellowCounter);
        int multiplier = Integer.parseInt(temp.charAt(temp.length()-1)+"");
        return total +  multiplier * yellowDice.getValue();

    }
}
