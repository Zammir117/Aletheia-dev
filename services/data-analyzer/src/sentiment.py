import numpy as np
import onnxruntime as ort
from tokenizers import Tokenizer
from scipy.special import softmax
import os

class SentimentEngine:
    def __init__(self, model_path):
        print(f"⚡ Cargando Motor ONNX Puro desde: {model_path}")

        # 1. Cargar Tokenizer (Carga el tokenizer.json directo)
        # En la carpeta del modelo debe estar 'tokenizer.json'
        tok_path = os.path.join(model_path, "tokenizer.json")
        if not os.path.exists(tok_path):
            raise Exception(f"No encuentro tokenizer.json en {model_path}")

        self.tokenizer = Tokenizer.from_file(tok_path)

        # Configurar Truncation y Padding manual
        self.tokenizer.enable_truncation(max_length=512)
        self.tokenizer.enable_padding(pad_id=1, pad_token="<pad>")

        # 2. Cargar Sesión ONNX
        model_file = os.path.join(model_path, "model.onnx")
        self.session = ort.InferenceSession(model_file)

        # Obtener nombres de inputs/outputs
        self.input_name = self.session.get_inputs()[0].name
        self.label_name = self.session.get_outputs()[0].name

    def predict_batch(self, texts):
        # 1. Tokenización Batch
        encoded = self.tokenizer.encode_batch(texts)

        # 2. Preparar tensores Numpy (Input IDs y Attention Mask)
        input_ids = np.array([e.ids for e in encoded], dtype=np.int64)
        attention_mask = np.array([e.attention_mask for e in encoded], dtype=np.int64)

        # 3. Inferencia
        inputs = {
            "input_ids": input_ids,
            "attention_mask": attention_mask
        }

        # Ejecutar modelo
        logits = self.session.run([self.label_name], inputs)[0]

        # 4. Softmax y Score (Igual que antes)
        probs = softmax(logits, axis=1)

        # Índices hardcoded para Roberta Sentiment (Neg=0, Neu=1, Pos=2)
        neg_id, pos_id = 0, 2

        scores = probs[:, pos_id] - probs[:, neg_id]
        return scores