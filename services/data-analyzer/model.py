import torch
from transformers import AutoModelForSequenceClassification, AutoTokenizer

model_id = "UMUTeam/roberta-spanish-sentiment-analysis"
save_path = "model.onnx"

# Cargar modelo y tokenizador
print("Cargando modelo original...")
tokenizer = AutoTokenizer.from_pretrained(model_id)
model = AutoModelForSequenceClassification.from_pretrained(model_id)
model.eval() # Modo evaluación

# Crear entrada de ejemplo (Dummy input)
inputs = tokenizer("Ejemplo de texto", return_tensors="pt")

# Exportar
print("Exportando a ONNX...")
torch.onnx.export(
    model,
    (inputs["input_ids"], inputs["attention_mask"]),
    save_path,
    input_names=['input_ids', 'attention_mask'],
    output_names=['logits'],
    dynamic_axes={
        'input_ids': {0: 'batch_size', 1: 'sequence_length'},
        'attention_mask': {0: 'batch_size', 1: 'sequence_length'},
        'logits': {0: 'batch_size'}
    },
    opset_version=14
)
print(f"¡Listo! Archivo creado: {save_path}")
