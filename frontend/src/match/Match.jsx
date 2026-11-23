import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from "react-router-dom";
import * as matchesApi from '../services/matches';
import useErrorModal from '../hooks/useErrorModal';
import './Game.css';
import tablero from '../static/images/tablero.png';
import knightBlack from '../static/images/HORSE-BLACK.png';
import knightWhite from '../static/images/HORSE-WHITE.png';
import kingBlack from '../static/images/KING-BLACK.png';
import kingWhite from '../static/images/KING-WHITE.png';
import bishopBlack from '../static/images/BISHOP-BLACK.png';
import bishopWhite from '../static/images/BISHOP-WHITE.png';
import pawnBlack from '../static/images/PAWN-BLACK.png';
import pawnWhite from '../static/images/PAWN-WHITE.png';
import rookWhite from '../static/images/TOWER-WHITE.png';
import rookBlack from '../static/images/TOWER-BLACK.png';
import queenWhite from '../static/images/QUEEN-WHITE.png';
import queenBlack from '../static/images/QUEEN-BLACK.png';

function Match() {

    const [matchName , setMatchName] = useState("");

    const [pieces, setPieces] = useState([]);
    const [movements, setMovements] = useState([]);

    const [color, setColor] = useState();

    const [turn, setTurn] = useState();

    const [jaque, setJaque] = useState();

    const [time, setTime] = useState();

    const [timeOpponent, setTimeOpponent] = useState();

    const [myTurn, setMyTurn] = useState(false);

    const [finPartida, setFinPartida] = useState(false);

    const [inicializado, setInicializado] = useState("false");
    

    // :match is either a match id or "new" (see the routes in App.jsx)
    const { match: matchId } = useParams();

    const [fromX, setFromX] = useState();
    const [fromY, setFromY] = useState();
    const [toX, setToX] = useState();
    const [toY, setToY] = useState();

    const [firstClick, setFirstClick] = useState(false);

    const {errorModal, showError} = useErrorModal();
    const navigate = useNavigate();
    


    const DrawBoard = () => {

        var canvas = document.getElementById("canvas");
        var ctx = canvas.getContext("2d");
        var image;
        // Pintamos el fondo del tablero:
        image = document.getElementById("source");
        ctx.drawImage(image, 0, 0, 800, 800);

        // Pintamos las piezas:
        pieces.map(piece => {
            var pieza = document.getElementById(piece.type + "-" + piece.color);
            if (pieza) {
                pieza.style.display = 'block';
                if (color === "BLACK") {
                    ctx.drawImage(pieza, 700 - ((piece.xposition - 1) * 100), 700 - ((piece.yposition - 1) * 100), 100, 100);
                } else {
                    ctx.drawImage(pieza, (piece.xposition - 1) * 100, (piece.yposition - 1) * 100, 100, 100);
                }
                pieza.style.display = 'none';
            } else {
                console.log("No se ha encontrado la pieza");
            }
        })
    }

    const partida = async () => {
        try {
            let match;
            if (matchId === "new") {
                // POST /api/v1/matches creates (and initializes) a new match for the current user
                match = await matchesApi.createMatch();
                // Show the real id in the URL, so reloading the page does not create another match
                // (only if the backend has saved the match and returned its id)
                if (match.id != null)
                    navigate(`/matches/${match.id}`, { replace: true });
            } else {
                match = await matchesApi.getMatch(matchId);
            }
            setMatchName(match.name);
            setPieces(match.board?.pieces ?? []);
            setMovements(match.commandsHistory);
            setInicializado("true");
        } catch (error) {
            console.error("Error loading match:", error);
        }
    }

    useEffect(() => {
        partida();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [matchId])

    const handleSubmit = (e) => { e.preventDefault(); }

    const handleChange = async (e) => {  }

    const handleButton = () => { }

    const refresco = () => { }
    const executeMove = async (x1, y1, x2, y2) => {
        let match;
        try {
            match = await matchesApi.movePiece(matchId, x1, y1, x2, y2);
        if (match.message) {
            showError(match.message);
        } else {
            setPieces(match.board?.pieces ?? []);
            setMovements(match.commandsHistory);
        }
        } catch (error) {
            console.error("Error moving piece:", error);
            showError("Error moving piece: " + error.response.data.message);
        }
     }

    const mover = async () => {
        executeMove(fromX, fromY, toX, toY);
    }

    const undo = async () => {
        try {
            const match = await matchesApi.undoMove(matchId);
            setPieces(match.board?.pieces ?? []);
            setMovements(match.commandsHistory);
        } catch (error) {
            showError("Error undoing move: " + error.response.data.message);
        }
    }

    const oMousePos = (evt) => { 

        var canvas = document.getElementById("canvas");
        var rect = canvas.getBoundingClientRect();
        var x = evt.clientX - rect.left;
        var y = evt.clientY - rect.top;
        var x1 = Math.floor(x / 100) + 1;
        var y1 = Math.floor(y / 100) + 1;
        console.log("x: " + x1 + " y: " + y1);
        if (!firstClick) {
            setFromX(x1);
            setFromY(y1);
            setFirstClick(true);
        } else {
            setToX(x1);
            setToY(y1);
            setFirstClick(false);
            executeMove(fromX,fromY,x1,y1);
        }
    }

    async function InicioTurno() { }

    const finTiempo = () => { }


    return (
        <React.Fragment>
            {inicializado === "false" &&
                <div>
                    <h1 style={{ textAlign: 'center' }}>Cargando tablero... </h1>
                </div>
            }
            <div className="container">
                {errorModal}                
                <hr></hr>
                <h1 style={{ marginTop: "200px" }}>Match: {matchName}</h1>
                <img id="source" src={tablero} alt="alt" style={{ display: 'none' }} />
                <img id="KNIGHT-BLACK" src={knightBlack} alt="alt" style={{ display: 'none' }} />
                <img id="KNIGHT-WHITE" src={knightWhite} alt="alt" style={{ display: 'none' }} />
                <img id="KING-BLACK" src={kingBlack} alt="alt" style={{ display: 'none' }} />
                <img id="KING-WHITE" src={kingWhite} alt="alt" style={{ display: 'none' }} />
                <img id="BISHOP-BLACK" src={bishopBlack} alt="alt" style={{ display: 'none' }} />
                <img id="BISHOP-WHITE" src={bishopWhite} alt="alt" style={{ display: 'none' }} />
                <img id="PAWN-BLACK" src={pawnBlack} alt="alt" style={{ display: 'none' }} />
                <img id="PAWN-WHITE" src={pawnWhite} alt="alt" style={{ display: 'none' }} />
                <img id="ROOK-WHITE" src={rookWhite} alt="alt" style={{ display: 'none' }} />
                <img id="ROOK-BLACK" src={rookBlack} alt="alt" style={{ display: 'none' }} />
                <img id="QUEEN-WHITE" src={queenWhite} alt="alt" style={{ display: 'none' }} />
                <img id="QUEEN-BLACK" src={queenBlack} alt="alt" style={{ display: 'none' }} />
                
                <h1 id="msg"></h1>

                <div style={{ marginTop: "200px" }}>
                    <label>
                        From column:
                        <input type="number" name="fromX" min={1} max={8} value={fromX} onChange={(e) => {setFromX(e.target.value)}} />
                    </label>&nbsp;&nbsp;
                    <label>
                        From row:
                        <input type="number" name="fromY" min={1} max={8} value={fromY} onChange={(e) => {setFromY(e.target.value)}} />
                    </label><br></br>
                    <label>
                        To column:
                        <input type="number" name="toX" min={1} max={8} value={toX} onChange={(e) => {setToX(e.target.value)}} />
                    </label>&nbsp;&nbsp;
                    <label>
                        To row:
                        <input type="number" name="toY" min={1} max={8} value={toY} onChange={(e) => {setToY(e.target.value)}} />
                    </label>
                    <div>
                    <button onClick={mover}>Move!</button>&nbsp;
                    <button onClick={undo}>Undo last move</button>
                </div>
                 
                </div>
                    
                <canvas id="canvas" width={800} height={800} onClick={oMousePos} style={{ marginTop: "1100px" }}> </canvas>

                {inicializado === "true" &&
                    <div>
                        <p>
                            
                        </p>
                        <p>
                            <DrawBoard />
                        </p>
                        <div style={{ marginTop: "500px" }}>
                            <h1>Match: {matchName}</h1>
                            <h2>Movements history</h2>
                            {movements!=null &&
                                <ul>
                                    {movements.map((movement, index) => (
                                        <li key={index}>{movement.description}</li>
                                    ))}
                               </ul>
                            }
                        </div>
                    </div>
                    
                }
            </div>
        </React.Fragment>
    )


}

export default Match;